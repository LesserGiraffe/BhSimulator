package net.seapanda.bunnyhop.simulator.model.interfaces;

import net.seapanda.bunnyhop.simulator.model.ModelReflection;

/**
 * {@link ModelReflection} オブジェクトを作成可能なクラスが持つインタフェース.
 *
 * @author K.Koike
 */
public interface ModelReflectionProvider extends Model {

  /** この 3D モデルの {@link ModelReflection} オブジェクトを作成する.*/
  ModelReflection createObjectReflection();
  
  /** この 3D モデルのリソースを共有する他の  {@link ModelReflection} オブジェクト の数. */
  int getNumShared();
}
