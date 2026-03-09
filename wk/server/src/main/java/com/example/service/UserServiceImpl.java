package com.example.service;

import java.util.Arrays;
import java.util.List;

import com.example.model.User;
import com.example.model.User2;

/**
 * UserService インターフェースの実装クラス。
 *
 * 【サーバー側にのみ存在するクラス】:
 *   このクラスは実際のビジネスロジックを持つ。
 *   クライアントはこのクラスの存在を知る必要がなく、
 *   UserService インターフェースだけを通じてリモート呼び出しを行う。
 *   これがリモーティングの重要な設計原則（実装の隠蔽）。
 *
 * 【Spring Bean としての登録】:
 *   application-context.xml でこのクラスが Bean として登録され、
 *   HttpInvokerServiceExporter に注入されることで HTTP 経由で公開される。
 *
 * 【今回のサンプル】:
 *   チュートリアル用のため、データはインメモリの固定データを使用する。
 *   実際のアプリでは DB アクセス(JPA/MyBatis等)に置き換える。
 */
public class UserServiceImpl implements UserService {

    /**
     * チュートリアル用のインメモリダミーデータ。
     * 実際のアプリでは DB から取得する。
     *
     * Arrays.asList は固定サイズのリストを返す。
     * List<User> として参照することで、インターフェースに依存した設計になる。
     */
    private static final List<User> USER_LIST = Arrays.asList(
            new User(1, "田中 太郎", "taro.tanaka@example.com"),
            new User(2, "鈴木 花子", "hanako.suzuki@example.com"),
            new User(3, "佐藤 次郎", "jiro.sato@example.com")
    );

    /**
     * 指定したIDのユーザーを1件取得する。
     *
     * 処理の流れ:
     *   1. クライアントから HTTP POST でシリアライズされたメソッド呼び出し情報が届く
     *   2. HttpInvokerServiceExporter がデシリアライズして当メソッドを呼び出す
     *   3. 戻り値の User オブジェクトをシリアライズして HTTP レスポンスで返す
     *
     * @param id 検索対象のユーザーID
     * @return 該当するユーザー。存在しない場合は null。
     * @throws Exception 
     */
    @Override
    public User findById(int id) throws Exception {
        System.out.println("[サーバー] findById 呼び出し: id=" + id);
        String str = null;          // null を代入
        System.out.println(str.length());
        throw new Exception();
//        return USER_LIST.stream()
//                .filter(user -> user.getId() == id)
//                .findFirst()
//                .orElse(null);
    }

    /**
     * 全ユーザーの一覧を取得する。
     *
     * List<User> は java.util.List → java.util.ArrayList(など) が Serializable を実装しているため、
     * HTTP Invoker でそのまま転送できる。
     *
     * @return ユーザー一覧
     */
    @Override
    public List<User> findAll() {
        System.out.println("[サーバー] findAll 呼び出し: 件数=" + USER_LIST.size());

        return USER_LIST;
    }

	@Override
	public int findUser(List<User> user, List<User2> user2) {
		// TODO 自動生成されたメソッド・スタブ
		User u1 = user.stream()
        .filter(u -> u.getId() == 2)
        .findFirst()
        .orElse(null);
		
		int u1Int =  u1.getId();
		
		User2 u2 = user2.stream()
		        .filter(u -> u.getId() == 2)
		        .findFirst()
		        .orElse(null);
				
		int u2Int =  u2.getId();
		return u2Int + u1Int;
	}


}
