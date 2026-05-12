# Spring Boot ToDo Application

[toc]

## 概要

- Spring Boot で ToDo アプリケーションを作るチュートリアルの完成品
- [こんな感じのアプリケーション (リンク先デモ動画。2024/08/22 時点のコードでの挙動)](https://d3ncjgm38tok6r.cloudfront.net/04_Exercises/0407_ToDo_Application/todo_application_demo.mp4)

### 想定している研修の進め方

- 研修生に以下の要領で進めてもらう
    - この完成品から、コードを穴開き状態にして研修生に配布する
    - テキストを読み進めながら、コードを言われた通りに書き進めて完成させる
        - **考えて書かせる、というよりは、まずは言われた通りに書いてもらう**
        - **そして、元々書かれているコードを理解してもらう**
        - これまでのチュートリアルより、圧倒的にコード量が多いので、より実践的なコードに触れてもらうのが目的
    - 出来上がったコードから、研修生側で追加でやりたいことがあれば、自由に書き足してもらう
        - **ここは各々考えながら機能を追加してもらう**
- 上記意図のため、研修で習ってない内容もガンガン混ぜる
    - Enum や Optional、Stream API など
    - もちろんテキスト内で随時補足する
- 2024/08/22 時点で、いくつかの機能が TODO コメントで先送りになっている
    - フォームのバリデーション、保存失敗時のエラーハンドリング、タスクの削除
    - 講師側で追加実装してもらっても良いし、研修生用の課題にしても良い

## 環境構築

1. Eclipse などの IDE で「既存 Maven プロジェクト」としてインポートする
2. Spring Boot アプリケーションを起動する
3. ホスト上で Flyway でマイグレーションを行う
    - `./mvnw flyway:migrate`
4. 任意の SQL クライアントで `todo_application` スキーマ及び `tasks` テーブルが作られていることを確認する
    - 接続情報は `compose.yaml` を参照

## アプリケーションの実行・停止

### Spring Boot アプリケーション

どちらか

- Eclipse などの IDE で「Spring Boot アプリケーション」として起動・停止する
- Maven で `./mvnw spring-boot:run` を実行する
    - 停止は `Ctrl + C` で

### MySQL コンテナ

- `Docker Compose Support` を使っているので、Spring Boot アプリケーションを起動すれば一緒に起動する
- もし個別に起動・停止したい場合は、以下のコマンドで

#### 起動

```
$ docker compose up -d
```

#### 停止

```
$ docker compose down
```

## 動作確認 URL

http://localhost:8080

## 使用ライブラリ

詳細は `pom.xml` を参照。特記事項が必要なもののみ以下記述

### Lombok

- これまでのチュートリアルで触れてこなかった Lombok を、ここでようやく使う
- テキスト内で取り扱い予定

### Thymeleaf Layout Dialect

https://ultraq.github.io/thymeleaf-layout-dialect/

- Thymeleaf の拡張ライブラリ
- 「共通の HTML レイアウト」という概念が Thymeleaf に存在しないので、それを追加する
- CSS や JS の読み込み、共通ヘッダーの読み込みで使用

### Flyway OSS Edition

公式よりこの Qiita の方が分かりやすい
https://qiita.com/opengl-8080/items/6368c19a06521b65a655

- DB マイグレーションツール
- 複数のエディションがあるが、そのうち OSS Edition を使用
    - https://documentation.red-gate.com/flyway/flyway-blog/the-flyway-engine-oss-open-source-software-and-redgate
- `migrations` ディレクトリ以下にある `.sql` ファイルを読み込んで DDL を実行するよう `pom.xml` で設定済み
    - 命名規則などは [上記記事の「バージョン番号について」を参照](https://qiita.com/opengl-8080/items/6368c19a06521b65a655#%E3%83%90%E3%83%BC%E3%82%B8%E3%83%A7%E3%83%B3%E7%95%AA%E5%8F%B7%E3%81%AB%E3%81%A4%E3%81%84%E3%81%A6)
- Flyway で管理するので Hibernate の `ddl-auto` 機能はオフにしている
    - より実践に即した形にするため
    - `Accessing Data with MySQL` で有効になっていた機能

### Bootstrap

※Java の依存関係ではないので `pom.xml` 記載無し

- 画面のデザイン組むのに時間を食って欲しくない意図もあり、せっかくなので CSS フレームワークにも触れてもらう
    - 極力 Java に時間を使って欲しいので、デザインで苦戦しないよう先回り
    - 画面の方が楽しくなって Java を放り出さないよう、CSS フレームワークで固める
- 上記意図もあり、基本的に Bootstrap で完結する程度のデザインに留めている
- それとは別に任意の CSS を当てたい時はどうするか？の解説用に、別で `style.css` も取り扱う想定

## ディレクトリ構成

- Spring Boot の基本構成である Repository パターンが基本
    - controllers + entities + repositories
- 上記に該当しないクラス群は、役割ごとにクラスをパッケージに切っている
    - beans, constants, forms
- 必要であれば services を作成して、そこにビジネスロジックを書く
    - 現状は、がっつりビジネスロジックを書くようなアプリケーションでもないため、未作成
    - **もっといろんな機能を追加したい場合は、 `services` を切ってそこに書くよう、指導してください**
    - (= Controller ベタ書き絶対ダメ)

### migrations

- Flyway のマイグレーションファイル置き場
- ここに以外に置いても読み込まないよう `pom.xml` で設定しているので注意

### src/main/java/com/example/demo/ 以下

#### beans

- Bean を集約するディレクトリ
    - どうしてもやらないと都合が悪い設定があったため、それを定義している
    - 各 Bean 内にコメントを書いているため、詳細はそちらに移譲
- 他にも Bean として登録したいクラスがあれば、ここに置く
- ここはテキスト上特筆しない予定
    - 穴開けもせず、最初からある状態にする

#### constants

- Enum などの定数クラスを集約するディレクトリ

#### controllers

- Controller を集約するディレクトリ

#### entities

- Spring Boot における `Entity` 、つまり `@Entity` アノテーションが付与されているクラスを集約するディレクトリ
- テーブルと 1:1 で対応する

#### forms

- View と Controller 間のデータを扱う POJO (DTO) を集約するディレクトリ
    - DB から取得した値を View に渡す (Controller→View)
    - HTML フォームから送信された値を Java 側で受け取る (View→Controller)

#### repositories

- `@Repository` アノテーションが付与されているクラスを集約するディレクトリ
- ここもテーブルと 1:1 で対応する

### src/main/resources

#### 直下

- `application.properties`

#### static

- CSS, JS 置き場

#### templates

- 共通ファイルの `layout.html` と、各 Controller 単位でディレクトリ分けされた HTML 群
- `layout.html` で前述の共通 CSS, JS を読み込み
    - ページ固有の CSS, JS がもし必要であれば、各ページごとの HTML に `head` タグを書いて読み込む
    - Thymeleaf Layout Dialect の `head element merging` 機能を使うことで実現
    - cf. https://ultraq.github.io/thymeleaf-layout-dialect/processors/decorate/#head-element-merging

### src/test 以下

現状未使用。アプリケーションの性質上、テストコードを書くようなロジックが無い。。
