/*
 * Copyright 2024 K.Koike
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.seapanda.bunnyhop.simulator.inputprocessor;

import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.seapanda.bunnyhop.simulator.SimulatorCtrl;
import net.seapanda.bunnyhop.simulator.geometry.RayTestHelper;
import net.seapanda.bunnyhop.simulator.geometry.RayTestHelper.RayTestResult;
import net.seapanda.bunnyhop.simulator.model.CollisionGroup;
import net.seapanda.bunnyhop.simulator.model.ModelReflection;
import net.seapanda.bunnyhop.simulator.model.RaspiCar;
import net.seapanda.bunnyhop.simulator.model.interfaces.Collidable;
import net.seapanda.bunnyhop.simulator.model.interfaces.Model;
import net.seapanda.bunnyhop.simulator.model.interfaces.ModelReflectionProvider;
import net.seapanda.bunnyhop.utility.reference.ReadOnlyBoolean;

/**
 * マウスとキーの入力操作を処理するクラス.
 *
 * @author K.Koike
 */
public class CustomInputProcessor extends InputAdapter {

  private final CameraInputController cameraCtrl;
  private final SimulatorCtrl simCtrl;
  private final RaspiCar raspiCar;
  private final ReadOnlyBoolean isMouseButtonPressed;

  /** Simulation Object 選択時の交差点. */
  private Vector3 pointOfReflection = new Vector3();
  /** ドラッグ中の 3D モデル. */
  private Model dragged;
  /** {@link dragged} を生成したオブジェクト. */
  private ModelReflectionProvider draggedProvider;
  /** 押されたマウスボタン. */
  private int buttonPressed = -1;
  /** 押されたキー. */
  private int keyPressed = -1;
  /** キーが押されたときに呼び出すコールバックメソッド. */
  private final AtomicReference<Consumer<Integer>> onKeyPressed =
      new AtomicReference<>(keyCode -> {});

  /**
   * コンストラクタ.
   *
   * @param camCtrl シミュレーション空間のカメラを制御するオブジェクト
   * @param simCtrl シミュレータ制御用オブジェクト
   * @param raspiCar 入力イベントで操作する {@link RaspiCar} オブジェクト
   * @param isMouseButtonPressed マウスボタンが押されているかどうかのフラグ
   */
  public CustomInputProcessor(
      CameraInputController camCtrl,
      SimulatorCtrl simCtrl,
      RaspiCar raspiCar,
      ReadOnlyBoolean isMouseButtonPressed) {
    this.cameraCtrl = camCtrl;
    this.simCtrl = simCtrl;
    this.raspiCar = raspiCar;
    this.isMouseButtonPressed = isMouseButtonPressed;
  }

  @Override
  public boolean keyDown(int keycode) {
    onKeyPressed.get().accept(keycode);
    keyPressed = keycode;
    if (raspiCar.getView().map(view -> view.keyDown(keycode)).orElse(false)) {
      return true;
    }
    if (isDeleteKey(keycode) && !isMouseButtonPressed.get()) {
      simCtrl.getSelectedModels().forEach(simCtrl::deleteModel);
      return true;
    }
    return false;
  }

  private boolean isDeleteKey(int keycode) {
    return (keycode == Keys.FORWARD_DEL || keycode == Keys.DEL);
  }

  @Override
  public boolean keyUp(int keycode) {
    keyPressed = -1;
    return false;
  }

  @Override
  public boolean touchDown(int screenX, int screenY, int pointer, int button) {
    buttonPressed = button;
    if (button == Buttons.LEFT) {
      return onLeftButtonPressed(screenX, screenY);
    }
    return false;
  }

  @Override
  public boolean touchUp(int screenX, int screenY, int pointer, int button) {
    buttonPressed = -1;
    if (button == Buttons.LEFT) {
      return onLeftButtonReleased();
    }
    return false;
  }

  @Override
  public boolean touchDragged(int screenX, int screenY, int pointer) {
    List<Model> selectedModels = simCtrl.getSelectedModels();
    if (buttonPressed != Buttons.LEFT
        || selectedModels.isEmpty()
        || !(selectedModels.getLast() instanceof  Collidable collidable)
        || !collidable.isDraggable()) {
      return false;
    }
    return dragReflection(screenX, screenY);
  }

  /** 左マウスボタンを押した時の処理を行う. */
  private boolean onLeftButtonPressed(int screenX, int screenY) {
    var cameraRay = new Ray().set(cameraCtrl.camera.getPickRay(screenX, screenY));
    Optional<RayTestResult<Collidable>> result = simCtrl.getRayTestHelper()
        .getIntersectedCollidable(cameraRay, cameraCtrl.camera.far, CollisionGroup.PHYSICAL_ENTITY);
    if (result.isEmpty()) {
      simCtrl.getSelectedModels().forEach(Model::deselect);
      return false;
    }
    Collidable newSelected = result.get().intersected();
    List<Model> selectedModels = simCtrl.getSelectedModels();
    if (keyPressed != Keys.SHIFT_LEFT && keyPressed != Keys.SHIFT_RIGHT) {
      selectedModels.forEach(Model::deselect);
    } else if (selectedModels.contains(newSelected)) {
      newSelected.deselect();
      return true;
    }
    pointOfReflection = result.get().pos();
    newSelected.select();
    return true;
  }

  /** 最後に選択されたオブジェクトの {@link ModelReflection} をドラッグする. */
  private boolean dragReflection(int screenX, int screenY) {
    if (dragged != null) {
      setPosOfDraggedObj(screenX, screenY);
      return true;
    }
    List<Model> selectedModels = simCtrl.getSelectedModels();
    if (!selectedModels.isEmpty()
        && selectedModels.getLast() instanceof ModelReflectionProvider provider) {
      provider.resetRotationIfTiltingOverly();
      draggedProvider = provider;
      dragged = simCtrl.createObjectReflection(provider);
      return true;
    }
    return false;
  }

  /** ドラッグ中の 3D モデルの位置を設定する. */
  private void setPosOfDraggedObj(int screenX, int screenY) {
    Ray ray = new Ray().set(cameraCtrl.camera.getPickRay(screenX, screenY));
    RayTestHelper.Config config =
        new RayTestHelper.Config().add(CollisionGroup.PHYSICAL_ENTITY, CollisionGroup.STAGE);
    if (draggedProvider instanceof Collidable collidable) {
      config.add(collidable);
    }
    simCtrl.getRayTestHelper()
        .getIntersectedCollidable(ray, cameraCtrl.camera.far, config)
        .ifPresent(res -> pointOfReflection = res.pos());
    dragged.setPosition(pointOfReflection);
  }

  /** 左マウスボタンを離した時の処理を行う. */
  private boolean onLeftButtonReleased() {
    if (dragged == null) {
      return false;
    }
    draggedProvider.setPosition(dragged.getPosition());
    simCtrl.deleteModel(dragged);
    draggedProvider = null;
    dragged = null;
    return true;
  }

  /** キーが押された時のイベントハンドラを設定する. */
  public void setOnKeyPressed(Consumer<Integer> handler) {
    if (handler != null) {
      onKeyPressed.set(handler);
    }
  }
}
