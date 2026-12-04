package net.seapanda.bunnyhop.simulator.model.interfaces;

import com.badlogic.gdx.graphics.g3d.RenderableProvider;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Disposable;
import net.seapanda.bunnyhop.utility.event.ConsumerInvoker;

/** 
 * シミュレーション空間の 3Dモデルが持つ共通のインタフェース.
 *
 * @author K.Koike
 */
public interface Model extends RenderableProvider, Disposable {

  /** この 3D モデルの位置を取得する. */
  Vector3 getPosition();

  /** この 3D モデルの位置を設定する. */
  void setPosition(Vector3 pos);

  /** この 3D モデルの位置を設定する.  (単位: degrees) */
  void rotateEuler(float yaw, float pitch, float roll);

  /** この 3D モデルが傾きすぎていた場合, その回転をリセットする. */
  default void resetRotationIfTiltingOverly() {}

  /** このオブジェクトを選択状態にする. */
  void select();

  /** このオブジェクトを非選択状態にする. */
  void deselect();

  /** このオブジェクトが選択状態かどうか調べる. */
  boolean isSelected();

  /** この 3D モデルに対するイベントハンドラの追加と削除を行うオブジェクトを返す. */
  CallbackRegistry getCallbackRegistry();

  /** {@link Model} に対してイベントハンドラを追加または削除する機能を規定したインタフェース. */
  interface CallbackRegistry {

    /** 3D モデルの選択状態が変更されたときのイベントハンドラのレジストリを取得する. */
    ConsumerInvoker<ModelSelectionEvent>.Registry getOnSelectionStateChanged();
  }

  /**
   * 3D モデルの選択状態が変更されたときの情報を格納したレコード.
   *
   * @param model 選択状態が変更された 3D モデル
   * @param isSelected {@code model} が選択された場合 true
   */
  record ModelSelectionEvent(Model model, boolean isSelected) {}
}
