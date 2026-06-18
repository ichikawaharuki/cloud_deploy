package com.example.demo.controllers;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Optional;

import javax.sql.DataSource;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.constants.Flash;
import com.example.demo.constants.TaskStatus;
import com.example.demo.entities.AuditLog;
import com.example.demo.entities.Task;
import com.example.demo.entities.User;
import com.example.demo.forms.ChangePasswordForm;
import com.example.demo.forms.CreateTaskForm;
import com.example.demo.forms.EditTaskForm;
import com.example.demo.forms.EditUserForm;
import com.example.demo.forms.SignUpForm;
import com.example.demo.forms.TaskSearchForm;
import com.example.demo.repositories.AuditLogRepository;
import com.example.demo.repositories.TaskRepository;
import com.example.demo.repositories.UserRepository;
import com.example.demo.utils.CsvUtils;

@Controller
@RequestMapping(path = "/")
public class TasksController {
  @Autowired
  private TaskRepository taskRepository;
  
  @Autowired
  private AuditLogRepository auditLogRepository;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private DataSource dataSource;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  /**
   * トップ画面 / タスク一覧画面
   */
  @GetMapping("/")
  @PreAuthorize("isAuthenticated()")
  public String index(Model model, HttpServletRequest request,
    @ModelAttribute TaskSearchForm taskSearchForm,
    @RequestParam(name = "page", defaultValue = "0") int page,
    @ModelAttribute("flashMessage") String flashMessage) {

    // ログイン中のユーザ情報を取得
    var loginUser = userRepository.findByUsername(request.getRemoteUser());
    if (loginUser == null || loginUser.isEmpty()) {
      // 取得できなかったらログアウトさせる
      return "redirect:/login?logout";
    }

    Pageable pageable = PageRequest.of(page, 20);

    Integer loginUserId = loginUser.get().getId();

    long notStartedCount = taskRepository.countByUserIdAndTaskStatus(loginUserId, TaskStatus.NOT_STARTED);

    long inProgressCount = taskRepository.countByUserIdAndTaskStatus(loginUserId, TaskStatus.IN_PROGRESS);

    long doneCount = taskRepository.countByUserIdAndTaskStatus(loginUserId, TaskStatus.DONE);

    long overdueCount = taskRepository.countOverdueTasks(loginUserId, LocalDateTime.now());

    var recentTasks = taskRepository.findTop5ByUserIdOrderByUpdatedAtDesc(loginUserId);

    Page<Task> taskPage = taskRepository.searchTasks(loginUser.get().getId(), taskSearchForm.getKeyword(), taskSearchForm.getTaskStatus(), taskSearchForm.getAssigneeId(), pageable);

    var tasks = taskPage.getContent();

    for (var task : recentTasks) {
      if (task.getAssigneeId() != null) {
        var assignee = userRepository.findById(task.getAssigneeId());

        if (assignee.isPresent()) {
          task.setAssigneeName(assignee.get().getUsername());
        } else {
          task.setAssigneeName("未設定");
        }
      } else {
        task.setAssigneeName("未設定");
      }
    }

    System.out.println(flashMessage);

    if (flashMessage != null && !flashMessage.isBlank()) {
      // model.addAttribute("flashType", flashType);
      model.addAttribute("flashType", Flash.WARNING);
      model.addAttribute("flashMessage", flashMessage);
    } else {
      model.addAttribute("flashType", Flash.SUCCESS);
      model.addAttribute("flashMessage", "ようこそ" + request.getRemoteUser() + "さん！");
    }
    
    model.addAttribute("notStartedCount", notStartedCount);
    model.addAttribute("inProgressCount", inProgressCount);
    model.addAttribute("doneCount", doneCount);
    model.addAttribute("overdueCount", overdueCount);
    model.addAttribute("recentTasks", recentTasks);

    model.addAttribute("entities", tasks);
    model.addAttribute("taskPage", taskPage);
    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", taskPage.getTotalPages());

    model.addAttribute("username", request.getRemoteUser());
    model.addAttribute("taskSearchForm", taskSearchForm);
    model.addAttribute("taskStatuses", TaskStatus.list());
    model.addAttribute("users", userRepository.findByEnabled(1));

    return "tasks/index";
  }


  /**
   * タスク作成画面
   */
  @GetMapping("/add")
  @PreAuthorize("isAuthenticated()")
  public String add(Model model, HttpServletRequest request) {

    // ログイン中のユーザ情報を取得
    var loginUser = userRepository.findByUsername(request.getRemoteUser());
    if (loginUser == null || loginUser.isEmpty()) {
      // 取得できなかったらログアウトさせる
      return "redirect:/login?logout";
    }

    model.addAttribute("createTaskForm", new CreateTaskForm());
    model.addAttribute("users", userRepository.findByEnabled(1));
    model.addAttribute("username", request.getRemoteUser());

    return "tasks/add";
  }


  /**
   * タスク作成画面内フォームからの送信先
   */
  @PostMapping("/add")
  @PreAuthorize("isAuthenticated()")
  public String create(@ModelAttribute @Validated CreateTaskForm createTaskForm,
      BindingResult result, RedirectAttributes redirectAttributes, HttpServletRequest request,
      Model model) {

    // ログイン中のユーザ情報を取得
    var loginUser = userRepository.findByUsername(request.getRemoteUser());
    if (loginUser == null || loginUser.isEmpty()) {
      // 取得できなかったらログアウトさせる
      return "redirect:/login?logout";
    }

    // バリデーション
    if (result.hasErrors()) {
      model.addAttribute("createTaskForm", createTaskForm);
      model.addAttribute("users", userRepository.findByEnabled(1));
      model.addAttribute("username", request.getRemoteUser());

      return "tasks/add";
    }
    
    // 不正な担当者ID対策
    if (createTaskForm.getAssigneeId() != null) {
      var assignee = userRepository.findById(createTaskForm.getAssigneeId());

      if (assignee.isEmpty() || !assignee.get().isEnabled()) {
        model.addAttribute("errorMessage", "有効な担当者を選択してください。");
        model.addAttribute("createTaskForm", createTaskForm);
        model.addAttribute("users", userRepository.findByEnabled(1));
        model.addAttribute("username", request.getRemoteUser());

        return "tasks/add";
      }
    }

    // TODO: 保存失敗時の処理
    var task = Task.factory(createTaskForm, loginUser.get().getId());
    taskRepository.save(task);
    
    auditLogRepository.save(AuditLog.factory(request.getRemoteUser(), "CREATE","TASK",task.getId(),"タスクを作成しました"));

    redirectAttributes.addFlashAttribute("flashType", Flash.SUCCESS);
    redirectAttributes.addFlashAttribute("flashMessage", "タスクが追加されました");

    return "redirect:/";
  }


  /**
   * タスク編集画面 存在しないタスクの id が指定された場合、タスク一覧画面に戻す
   */
  @GetMapping("/edit/{taskId}")
  @PreAuthorize("isAuthenticated()")
  public String edit(@PathVariable("taskId") Integer taskId, Model model,
      RedirectAttributes redirectAttributes, HttpServletRequest request) {
    var task = taskRepository.findById(taskId);

    // ログイン中のユーザ情報を取得
    var loginUser = userRepository.findByUsername(request.getRemoteUser());
    if (loginUser == null || loginUser.isEmpty()) {
      // 取得できなかったらログアウトさせる
      return "redirect:/login?logout";
    }

    // 対象のタスクが存在しなかったらトップページにリダイレクト
    if (task.isEmpty()) {
      redirectAttributes.addFlashAttribute("flashType", Flash.WARNING);
      var msg =
          (new StringBuilder().append("タスクが存在しません (id: ").append(taskId).append(")")).toString();
      redirectAttributes.addFlashAttribute("flashMessage", msg);

      return "redirect:/";
    }

    var editTaskForm = EditTaskForm.factory(task.get());
    model.addAttribute("editTaskForm", editTaskForm);
    model.addAttribute("taskStatuses", TaskStatus.list());
    model.addAttribute("users", userRepository.findByEnabled(1));
    model.addAttribute("username", request.getRemoteUser());

    return "tasks/edit";
  }


  /**
   * タスク編集画面内フォームからの送信先 存在しないタスクの id が指定された場合、タスク一覧画面に戻す
   */
  @PostMapping("/edit/{taskId}")
  @PreAuthorize("isAuthenticated()")
  public String update(@PathVariable("taskId") Integer taskId,
      @ModelAttribute EditTaskForm editTaskForm, RedirectAttributes redirectAttributes,
      HttpServletRequest request) {
    var task = taskRepository.findById(taskId);

    // ログイン中のユーザ情報を取得
    var loginUser = userRepository.findByUsername(request.getRemoteUser());
    if (loginUser == null || loginUser.isEmpty()) {
      // 取得できなかったらログアウトさせる
      return "redirect:/login?logout";
    }

    // 対象のタスクが存在しなかったらトップページにリダイレクト
    if (task.isEmpty()) {
      redirectAttributes.addFlashAttribute("flashType", Flash.WARNING);
      var msg =
          (new StringBuilder().append("タスクが存在しません (id: ").append(taskId).append(")")).toString();
      redirectAttributes.addFlashAttribute("flashMessage", msg);

      return "redirect:/";
    }
    
    if (editTaskForm.getAssigneeId() != null) {
      var assignee = userRepository.findById(editTaskForm.getAssigneeId());

      if (assignee.isEmpty() || !assignee.get().isEnabled()) {
        redirectAttributes.addFlashAttribute("flashType", Flash.WARNING);
        redirectAttributes.addFlashAttribute("flashMessage", "有効な担当者を選択してください。");

        return "redirect:/edit/" + taskId;
      }
    }

    // TODO: 保存失敗時の処理
    var updatedTask = Task.factory(task.get(), editTaskForm);
    taskRepository.save(updatedTask);
    auditLogRepository.save(AuditLog.factory(request.getRemoteUser(),"UPDATE","TASK",updatedTask.getId(),"タスクを更新しました"));

    redirectAttributes.addFlashAttribute("flashType", Flash.SUCCESS);
    redirectAttributes.addFlashAttribute("flashMessage", "タスクを更新しました");

    return "redirect:/";
  }

  // TODO: タスク削除
  @PostMapping("/tasks/{id}/delete")
  @PreAuthorize("isAuthenticated()")
  public String deleteTask(
    @PathVariable Integer id,
    Principal principal,
    RedirectAttributes redirectAttributes) {

    User loginUser = userRepository.findByUsername(principal.getName()).orElseThrow();

    Optional<Task> taskOpt = taskRepository.findByIdAndUserId(id, loginUser.getId());

    if (taskOpt.isEmpty()) {
      redirectAttributes.addFlashAttribute("flashMessage", "削除対象のタスクが存在しません。");
      redirectAttributes.addFlashAttribute("flashType", Flash.WARNING);
      return "redirect:/";
    }

    taskRepository.delete(taskOpt.get());

    redirectAttributes.addFlashAttribute("flashMessage", "タスクを削除しました。");
    redirectAttributes.addFlashAttribute("flashType", Flash.SUCCESS);

    return "redirect:/";
  }
  
  
  @GetMapping("/login")
  @PreAuthorize("permitAll")
  public String loginPage() {
    return "login";
  }

  @GetMapping("/signup")
  @PreAuthorize("permitAll")
  public String signupPage(Model model) {
    model.addAttribute("signUpForm", new SignUpForm());
    return "signup";
  }

  @PostMapping("/signup")
  @PreAuthorize("permitAll")
  public String signupPage(@ModelAttribute SignUpForm signUpForm,
      HttpServletRequest request,
      Model model) {
	  
	if (signUpForm.getUsername() == null || signUpForm.getUsername().isBlank()) {
	  model.addAttribute("errorMessage", "ユーザー名を入力してください。");
	  model.addAttribute("signUpForm", signUpForm);
	  return "signup";
	}

	if (signUpForm.getPassword() == null || signUpForm.getPassword().isBlank()) {
	  model.addAttribute("errorMessage", "パスワードを入力してください。");
	  model.addAttribute("signUpForm", signUpForm);
	  return "signup";
	}

	if (signUpForm.getPasswordConfirm() == null || signUpForm.getPasswordConfirm().isBlank()) {
	  model.addAttribute("errorMessage", "パスワード確認を入力してください。");
	  model.addAttribute("signUpForm", signUpForm);
	  return "signup";
	}

    if (!signUpForm.getPassword().equals(signUpForm.getPasswordConfirm())) {
      model.addAttribute("errorMessage", "パスワードとパスワード確認が一致しません。");
      model.addAttribute("signUpForm", signUpForm);
      return "signup";
    }
    
    if (isWeakPassword(signUpForm.getPassword())) {
    	  model.addAttribute("errorMessage", "パスワードは8文字以上で、英字と数字をそれぞれ1文字以上含めてください。");
    	  model.addAttribute("signUpForm", signUpForm);
    	  return "signup";
    }

    var existsUser = userRepository.findByUsername(signUpForm.getUsername());
    if (existsUser.isPresent()) {
      model.addAttribute("errorMessage", "このユーザー名は既に使用されています。");
      model.addAttribute("signUpForm", signUpForm);
      return "signup";
    }

    var user = User.factory();

    user.setUsername(signUpForm.getUsername());
    user.setPassword(
        PasswordEncoderFactories.createDelegatingPasswordEncoder()
            .encode(signUpForm.getPassword()));
    user.setEnabled(1);

    userRepository.save(user);

    jdbcTemplate.update(
        "insert into authorities(username, authority) values (?, ?)",
        signUpForm.getUsername(),
        "ROLE_USER");

    return "redirect:/login";
  }

  /**
   * パスワード変更画面
   */
  @GetMapping("/password")
  @PreAuthorize("isAuthenticated()")
  public String passwordPage(Model model) {
    model.addAttribute("changePasswordForm", new ChangePasswordForm());
    return "password";
  }


  /**
   * パスワード変更処理
   */
  @PostMapping("/password")
  @PreAuthorize("isAuthenticated()")
  public String changePassword(@ModelAttribute ChangePasswordForm changePasswordForm,
      HttpServletRequest request,
      Model model) {

    var loginUser = userRepository.findByUsername(request.getRemoteUser());

    if (loginUser == null || loginUser.isEmpty()) {
      return "redirect:/login?logout";
    }

    var user = loginUser.get();

    PasswordEncoder passwordEncoder =
        PasswordEncoderFactories.createDelegatingPasswordEncoder();

    if (!passwordEncoder.matches(
        changePasswordForm.getCurrentPassword(),
        user.getPassword())) {

      model.addAttribute("errorMessage", "現在のパスワードが正しくありません。");
      model.addAttribute("changePasswordForm", changePasswordForm);
      return "password";
    }

    if (!changePasswordForm.getNewPassword()
        .equals(changePasswordForm.getNewPasswordConfirm())) {

      model.addAttribute("errorMessage", "新しいパスワードと確認用パスワードが一致しません。");
      model.addAttribute("changePasswordForm", changePasswordForm);
      return "password";
    }
    
    if (isWeakPassword(changePasswordForm.getNewPassword())) {
      model.addAttribute("errorMessage", "新しいパスワードは8文字以上で、英字と数字をそれぞれ1文字以上含めてください。");
      model.addAttribute("changePasswordForm", changePasswordForm);
      return "password";
    }

    user.setPassword(passwordEncoder.encode(changePasswordForm.getNewPassword()));
    userRepository.save(user);

    model.addAttribute("successMessage", "パスワードを変更しました。");
    model.addAttribute("changePasswordForm", new ChangePasswordForm());

    return "password";
  }

  /**
   * ユーザー一覧画面
   */
  @GetMapping("/users")
  @PreAuthorize("hasRole('ADMIN')")
  public String usersPage(Model model, HttpServletRequest request,
    @RequestParam(name = "keyword", required = false) String keyword) {
  
    if (keyword != null && !keyword.isBlank()) {
      model.addAttribute("users", userRepository.findByUsernameContaining(keyword));
    } else {
      model.addAttribute("users", userRepository.findAll());
    }

    model.addAttribute("auditLogs",auditLogRepository.findAllByOrderByCreatedAtDesc());
    model.addAttribute("keyword", keyword);
    model.addAttribute("username", request.getRemoteUser());
    
    return "users";
  }

  /**
   * ユーザー有効/無効切替処理
   */
  @PostMapping("/users/toggle/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public String toggleUser(@PathVariable("id") Integer id,
      RedirectAttributes redirectAttributes,
      HttpServletRequest request) {

    var user = userRepository.findById(id);

    if (user.isEmpty()) {
      redirectAttributes.addFlashAttribute("errorMessage", "対象ユーザーが存在しません。");
      return "redirect:/users";
    }

    if (user.get().getUsername().equals(request.getRemoteUser())) {
      redirectAttributes.addFlashAttribute("errorMessage", "ログイン中のユーザーは変更できません。");
      return "redirect:/users";
    }

    var targetUser = user.get();

    if (targetUser.getEnabled() == 1) {
      targetUser.setEnabled(0);
      redirectAttributes.addFlashAttribute("successMessage", "ユーザーを無効化しました。");
    } else {
      targetUser.setEnabled(1);
      redirectAttributes.addFlashAttribute("successMessage", "ユーザーを有効化しました。");
    }

    userRepository.save(targetUser);

    return "redirect:/users";
  }

  /**
   * ユーザー編集画面
   */
  @GetMapping("/users/edit/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public String editUserPage(@PathVariable("id") Integer id,
      Model model,
      RedirectAttributes redirectAttributes,
      HttpServletRequest request) {

    var user = userRepository.findById(id);

    if (user.isEmpty()) {
      redirectAttributes.addFlashAttribute("errorMessage", "対象ユーザーが存在しません。");
      return "redirect:/users";
    }

    var editUserForm = new EditUserForm();
    editUserForm.setId(user.get().getId());
    editUserForm.setUsername(user.get().getUsername());
    editUserForm.setEnabled(user.get().getEnabled());

    model.addAttribute("editUserForm", editUserForm);
    model.addAttribute("username", request.getRemoteUser());

    return "user-edit";
  }

  /**
   * ユーザー編集更新処理
   */
  @PostMapping("/users/edit/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public String updateUser(@PathVariable("id") Integer id,
      @ModelAttribute EditUserForm editUserForm,
      RedirectAttributes redirectAttributes,
      Model model,
      HttpServletRequest request) {

    var user = userRepository.findById(id);

    if (user.isEmpty()) {
      redirectAttributes.addFlashAttribute("errorMessage", "対象ユーザーが存在しません。");
      return "redirect:/users";
    }

    if (editUserForm.getUsername() == null || editUserForm.getUsername().isBlank()) {
      model.addAttribute("errorMessage", "ユーザー名を入力してください。");
      model.addAttribute("editUserForm", editUserForm);
      model.addAttribute("username", request.getRemoteUser());
      return "user-edit";
    }

    var existingUser = userRepository.findByUsername(editUserForm.getUsername());

    if (existingUser.isPresent()
        && !existingUser.get().getId().equals(id)) {
      model.addAttribute("errorMessage", "このユーザー名は既に使用されています。");
      model.addAttribute("editUserForm", editUserForm);
      model.addAttribute("username", request.getRemoteUser());
      return "user-edit";
    }

    var targetUser = user.get();
    var oldUsername = targetUser.getUsername();

    targetUser.setUsername(editUserForm.getUsername());
    targetUser.setEnabled(editUserForm.getEnabled());

    userRepository.save(targetUser);

    if (!oldUsername.equals(editUserForm.getUsername())) {
      jdbcTemplate.update(
          "update authorities set username = ? where username = ?",
          editUserForm.getUsername(),
          oldUsername);
    }

    redirectAttributes.addFlashAttribute("successMessage", "ユーザー情報を更新しました。");

    return "redirect:/users";
  }

  /**
   * パスワード強度チェック ENV_DEPLOY_CURRICULUM-7
   */
  private boolean isWeakPassword(String password) {
	if (password == null) {
	  return true;
	}

	if (password.length() < 8) {
	  return true;
	}

	if (!password.matches(".*[a-zA-Z].*")) {
	  return true;
	}

	if (!password.matches(".*[0-9].*")) {
	  return true;
	}

	return false;
  }

  private UserDetails makeUser(String user, String pass, String role) {
	  return org.springframework.security.core.userdetails.User
			    .withUsername(user)
        .password(PasswordEncoderFactories.createDelegatingPasswordEncoder().encode(pass))
        .roles(role).build();
  }

  /**
   * CSV出力機能（ユーザー出力） ENV_DEPLOY_CURRICULUM-12
   */
  @GetMapping("/users/csv")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<byte[]> downloadUsersCsv() {

    var users = userRepository.findAll();

    StringBuilder csv = new StringBuilder();

    csv.append("\uFEFF");
    csv.append("ユーザーID,ユーザー名,有効状態,権限\n");

    for (var user : users) {

      var authorities = jdbcTemplate.queryForList(
        "select authority from authorities where username = ?",
        String.class,
        user.getUsername());

      String authorityText = String.join(" / ", authorities);

      csv.append(user.getId()).append(",");
      csv.append(CsvUtils.escape(user.getUsername())).append(",");
      csv.append(user.isEnabled() ? "有効" : "無効").append(",");
      csv.append(CsvUtils.escape(authorityText));
      csv.append("\n");
    }

    byte[] bytes = csv.toString().getBytes(StandardCharsets.UTF_8);

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
    headers.setContentDisposition(
      ContentDisposition.attachment()
          .filename("users.csv", StandardCharsets.UTF_8)
          .build());

    headers.setCacheControl("no-cache, no-store, must-revalidate");
    headers.add("Pragma", "no-cache");
    headers.add("Expires", "0");

    return ResponseEntity.ok()
      .headers(headers)
      .body(bytes);
  }

  /**
   * CSV出力機能（タスク出力） ENV_DEPLOY_CURRICULUM-12
   */
  @GetMapping("/tasks/csv")
  @PreAuthorize("isAuthenticated()")
  public ResponseEntity<byte[]> downloadTasksCsv(HttpServletRequest request) {

    var loginUser = userRepository.findByUsername(request.getRemoteUser());

    if (loginUser == null || loginUser.isEmpty()) {
      return ResponseEntity.notFound().build();
    }

    var tasks = taskRepository.findByUserId(loginUser.get().getId());

    StringBuilder csv = new StringBuilder();

    csv.append("\uFEFF");
    csv.append("タスクID,タイトル,担当者,ステータス,開始日時,期限,作成日時,更新日時\n");

    for (var task : tasks) {
      
      String assigneeName = "未設定";

      if (task.getAssigneeId() != null) {
        var assignee = userRepository.findById(task.getAssigneeId());

        if (assignee.isPresent()) {
          assigneeName = assignee.get().getUsername();
        }
      }

      csv.append(task.getId()).append(",");
      csv.append(CsvUtils.escape(task.getTitle())).append(",");
      csv.append(CsvUtils.escape(assigneeName)).append(",");
      csv.append(task.getTaskStatus()).append(",");
      csv.append(task.startTime()).append(",");
      csv.append(task.dueTime()).append(",");
      csv.append(task.createdAt()).append(",");
      csv.append(task.updatedAt()).append("\n");
    }

    byte[] bytes = csv.toString().getBytes(StandardCharsets.UTF_8);

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
    headers.setContentDisposition(
        ContentDisposition.attachment()
            .filename("tasks.csv", StandardCharsets.UTF_8)
            .build());
    
    // CSVキャッシュ防止
    headers.setCacheControl("no-cache, no-store, must-revalidate");
    headers.add("Pragma", "no-cache");
    headers.add("Expires", "0");

    return ResponseEntity.ok()
      .headers(headers)
      .body(bytes);
  }
}
