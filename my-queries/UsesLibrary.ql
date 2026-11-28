/**
 * @name 指定したライブラリを使っている箇所
 * @kind problem
 * @id my/uses-library
 * @problem.severity recommendation
 */
import java

from Call call, Callable target, RefType t
where
  target = call.getCallee() and                       // 呼び出し先のメソッドと
  t = target.getDeclaringType() and                   // そのメソッドを持つクラス
  t.getPackage().getName().matches("java.sql%")       // ← 調べたいパッケージ名に変える
select call,
  call.getEnclosingCallable().getName() + " が " +
  t.getQualifiedName() + "." + target.getName() +     // パッケージ名付きのクラス名
  " を呼んでいる（提供元: " + t.getFile().getAbsolutePath() + "）"  // クラスが入っている場所
