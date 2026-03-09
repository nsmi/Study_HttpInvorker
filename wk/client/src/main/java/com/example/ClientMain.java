package com.example;

import java.util.Arrays;
import java.util.List;

import org.springframework.context.support.ClassPathXmlApplicationContext;

import com.example.model.User;
import com.example.model.User2;
import com.example.service.UserService;

/**
 * クライアント側のエントリーポイント。
 *
 * 処理の流れ:
 *   1. ClassPathXmlApplicationContext で cfg.xml を読み込む
 *      → Spring IoC コンテナが起動し、HttpInvokerProxyFactoryBean が初期化される
 *      → userService という名前で UserService の HTTP通信プロキシが登録される
 *
 *   2. ctx.getBean("userService", UserService.class) でプロキシを取得する
 *      → 見た目はローカルオブジェクトだが、実態はリモート呼び出しを行うプロキシ
 *
 *   3. userService.findAll() などを呼び出す
 *      → プロキシがメソッド呼び出しをシリアライズして HTTP POST
 *      → サーバーが処理して戻り値をシリアライズして返す
 *      → プロキシがデシリアライズして呼び出し元に返す
 *
 * 実行方法:
 *   前提: サーバー側を Tomcat にデプロイして起動しておくこと
 *   コマンド: cd client && mvn exec:java
 */
public class ClientMain {
    private static final List<User> USER_LIST = Arrays.asList(
            new User(1, "田中 太郎", "taro.tanaka@example.com"),
            new User(2, "鈴木 花子", "hanako.suzuki@example.com"),
            new User(3, "佐藤 次郎", "jiro.sato@example.com")
    );
    
    private static final List<User2> USER_LIST2 = Arrays.asList(
            new User2(1, "田中 太郎", "taro.tanaka@example.com"),
            new User2(2, "鈴木 花子", "hanako.suzuki@example.com"),
            new User2(3, "佐藤 次郎", "jiro.sato@example.com")
    );

    public static void main(String[] args) {
    	
    	

        System.out.println("==============================================");
        System.out.println(" Spring HTTP Invoker クライアント 起動");
        System.out.println("==============================================");

        /*
         * ClassPathXmlApplicationContext:
         *   クラスパス上の XML ファイルから Spring IoC コンテナを初期化するクラス。
         *   "cfg.xml" は src/main/resources/cfg.xml がクラスパスに含まれるため解決できる。
         *
         *   このコンストラクタ呼び出しで:
         *     - cfg.xml の Bean 定義を読み込む
         *     - HttpInvokerProxyFactoryBean が初期化される
         *     - serviceUrl への接続準備が整う（まだ HTTP 通信はしない）
         *
         *   try-with-resources でコンテキストを自動クローズする。
         *   クローズしないとスレッドが残りプログラムが終了しないことがある。
         */
        try (ClassPathXmlApplicationContext ctx =
                     new ClassPathXmlApplicationContext("cfg.xml")) {

            /*
             * userService Bean を取得する。
             *   型は UserService インターフェース。
             *   実態は HttpInvokerProxyFactoryBean が生成した動的プロキシ。
             *   メソッド呼び出しのたびに HTTP 通信が発生する。
             */
            UserService userService = ctx.getBean("userService", UserService.class);

            // --------------------------------------------------
            // テスト1: 全ユーザーの取得
            // --------------------------------------------------
            System.out.println("\n--- findAll() 呼び出し ---");
            List<User> users = userService.findAll();
            System.out.println("取得件数: " + users.size() + " 件");
            for (User user : users) {
                // User#toString() の結果が表示される
                System.out.println("  " + user);
            }

            // --------------------------------------------------
            // テスト2: ID指定での1件取得（存在するID）
            // --------------------------------------------------
            System.out.println("\n--- findById(1) 呼び出し ---");
            User user1 = userService.findById(1);
            System.out.println("取得結果: " + user1);
            
            // --------------------------------------------------
            // テストtmp: ID指定での1件取得（存在するID）
            // --------------------------------------------------
            System.out.println("\n--- findUser 呼び出し ---");
            int countUser = userService.findUser(USER_LIST, USER_LIST2);
            System.out.println(countUser);
            
            // --------------------------------------------------
            // テスト3: ID指定での1件取得（存在しないID）
            // --------------------------------------------------
            System.out.println("\n--- findById(999) 呼び出し（存在しないID）---");
            User notFound = userService.findById(999);
            System.out.println("取得結果: " + notFound); // null が返るはず
            

        } catch (Exception e) {
            /*
             * 接続エラー時の対処:
             *   - サーバーが起動しているか確認する
             *   - cfg.xml の serviceUrl が正しいか確認する
             *   - WAR のコンテキストパスが /server になっているか確認する
             */
            System.err.println("エラーが発生しました: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\n==============================================");
        System.out.println(" 処理完了");
        System.out.println("==============================================");
    }
}
