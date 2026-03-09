package com.example.service;

import java.util.List;

import com.example.model.User;
import com.example.model.User2;

/**
 * ユーザーサービスのインターフェース。
 *
 * 【Spring HTTP Invoker における役割】:
 *   HTTP Invoker では、クライアントとサーバーが同一のインターフェースを共有することで
 *   リモート呼び出しを実現する。
 *
 *   サーバー側:
 *     このインターフェースの実装クラス（UserServiceImpl）が実際のロジックを持つ。
 *     HttpInvokerServiceExporter がこのインターフェースをHTTP経由で公開する。
 *
 *   クライアント側:
 *     HttpInvokerProxyFactoryBean がこのインターフェースを実装したプロキシを生成する。
 *     クライアントはプロキシを通じて、ローカルメソッド呼び出しと同じ感覚で
 *     リモートのサーバー処理を実行できる。
 *
 * 【パターン1でのインターフェース共有】:
 *   このインターフェースは server の classes.jar に含まれており、
 *   クライアントが依存することでクライアント側でもこのインターフェースを利用できる。
 */
public interface UserService {

    /**
     * 指定したIDのユーザーを1件取得する。
     *
     * @param id 検索対象のユーザーID
     * @return 該当するユーザー。存在しない場合は null。
     * @throws Exception 
     */
    User findById(int id) throws Exception;

    /**
     * 全ユーザーの一覧を取得する。
     *
     * 戻り値の List も Serializable を実装しているため、
     * HTTP Invoker でそのまま転送できる。
     *
     * @return ユーザー一覧（0件の場合は空リスト）
     */
    List<User> findAll();
    
    int findUser(List<User> user, List<User2> user2);
}
