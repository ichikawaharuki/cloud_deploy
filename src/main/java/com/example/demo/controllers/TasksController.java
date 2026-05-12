package com.example.demo.controllers;

import javax.sql.DataSource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.demo.constants.Flash;
import com.example.demo.constants.TaskStatus;
import com.example.demo.entities.Task;
import com.example.demo.forms.CreateTaskForm;
import com.example.demo.forms.EditTaskForm;
import com.example.demo.forms.SignUpForm;
import com.example.demo.repositories.TaskRepository;
import com.example.demo.repositories.UserRepository;

@Controller
@RequestMapping(path = "/")
public class TasksController {
  @Autowired
  private TaskRepository taskRepository;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private DataSource dataSource;

  /**
   * トップ画面 / タスク一覧画面
   */
  @GetMapping("/")
  @PreAuthorize("isAuthenticated()")
  public String index(Model model, HttpServletRequest request,
      @ModelAttribute("flashMessage") String flashMessage,
      @ModelAttribute("flashType") Object flashType) {

    // ログイン中のユーザ情報を取得
    var loginUser = userRepository.findByUsername(request.getRemoteUser());
    if (loginUser == null || loginUser.isEmpty()) {
      // 取得できなかったらログアウトさせる
      return "redirect:/login?logout";
    }

    var tasks = taskRepository.findByUserId(loginUser.get().getId());

    System.out.println(flashMessage);

    if (flashMessage != null && !flashMessage.isBlank()) {
      // model.addAttribute("flashType", flashType);
      model.addAttribute("flashType", Flash.WARNING);
      model.addAttribute("flashMessage", flashMessage);
    } else {
      model.addAttribute("flashType", Flash.SUCCESS);
      model.addAttribute("flashMessage", "ようこそ" + request.getRemoteUser() + "さん！");
    }

    model.addAttribute("entities", tasks);
    model.addAttribute("username", request.getRemoteUser());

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
      model.addAttribute("username", request.getRemoteUser());

      return "tasks/add";
    }

    // TODO: 保存失敗時の処理
    var task = Task.factory(createTaskForm, loginUser.get().getId());
    taskRepository.save(task);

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

    // TODO: 保存失敗時の処理
    var updatedTask = Task.factory(task.get(), editTaskForm);
    taskRepository.save(updatedTask);

    redirectAttributes.addFlashAttribute("flashType", Flash.SUCCESS);
    redirectAttributes.addFlashAttribute("flashMessage", "タスクを更新しました");

    return "redirect:/";
  }

  // TODO: タスク削除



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
  public String signupPage(@ModelAttribute SignUpForm signUpForm, HttpServletRequest request,
      Model model) {
    System.out.println(signUpForm.getUsername());
    System.out.println(signUpForm.getPassword());
    System.out.println(PasswordEncoderFactories.createDelegatingPasswordEncoder()
        .encode(signUpForm.getPassword()));

    model.addAttribute("username", request.getRemoteUser());

    return "signup";
  }

  private UserDetails makeUser(String user, String pass, String role) {
    return User.withUsername(user)
        .password(PasswordEncoderFactories.createDelegatingPasswordEncoder().encode(pass))
        .roles(role).build();
  }
}
