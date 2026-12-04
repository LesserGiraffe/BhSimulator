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

package net.seapanda.bunnyhop.simulator;

import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.kotcrab.vis.ui.widget.VisImage;
import com.kotcrab.vis.ui.widget.VisTable;
import java.util.function.Supplier;
import net.seapanda.bunnyhop.simulator.SimulatorManifest.Assets.Image;
import net.seapanda.bunnyhop.simulator.model.Box;
import net.seapanda.bunnyhop.simulator.model.Lamp;
import net.seapanda.bunnyhop.simulator.model.RaspiCar;
import net.seapanda.bunnyhop.simulator.ui.BoxCtrlView;
import net.seapanda.bunnyhop.simulator.ui.CameraManualView;
import net.seapanda.bunnyhop.simulator.ui.CtrlPanelView;
import net.seapanda.bunnyhop.simulator.ui.FpsCounterView;
import net.seapanda.bunnyhop.simulator.ui.LampCtrlView;
import net.seapanda.bunnyhop.simulator.ui.ModelCountView;
import net.seapanda.bunnyhop.simulator.ui.ModelCreationView;
import net.seapanda.bunnyhop.simulator.ui.RaspiCarCtrlView;
import net.seapanda.bunnyhop.simulator.ui.UiUtil;
import net.seapanda.bunnyhop.simulator.ui.ViewFactory;

/**
 * シミュレータの UI コンポーネントを作成する機能を提供するクラス.
 *
 * @author K.Koike
 */
public class ViewFactoryImpl implements ViewFactory {

  private final Image imageInfo;
  private final SimulatorCtrl simCtrl;
  private final Graphics graphics;
  private final int maxModels;
  private final Supplier<? extends Integer> fnGetModels;
  private final Supplier<? extends Vector3> fnGetInitialModelPos;
  private final UiUtil uiUtil;

  /**
   * コンストラクタ.
   *
   * @param imageInfo マニフェストに記された画像情報を格納したオブジェクト.
   * @param simCtrl 3D モデルの生成, 削除および選択状態を操作するオブジェクト
   * @param graphics UI コンポーネントを描画するウィンドウに紐づく {@link Graphics} オブジェクト
   * @param maxModels シミュレーション空間に存在可能なモデルの最大数
   * @param fnGetModels シミュレーション空間の 3D モデルの数を取得する関数
   * @param fnGetInitialModelPos モデルの初期位置を取得する関数
   * @param uiUtil UI 構築のためのユーティリティオブジェクト
   */
  ViewFactoryImpl(
      Image imageInfo,
      SimulatorCtrl simCtrl,
      Graphics graphics,
      int maxModels,
      Supplier<? extends Integer> fnGetModels,
      Supplier<? extends Vector3> fnGetInitialModelPos,
      UiUtil uiUtil) {
    this.imageInfo = imageInfo;
    this.simCtrl = simCtrl;
    this.graphics = graphics;
    this.maxModels = maxModels;
    this.fnGetModels = fnGetModels;
    this.fnGetInitialModelPos = fnGetInitialModelPos;
    this.uiUtil = uiUtil;
  }

  @Override
  public Actor createCtrlPaneView() {
    var cameraManualView = new CameraManualView(imageInfo.povCtrl, uiUtil);
    var imageFilePaths = new ModelCreationView.ImageFilePaths(
         imageInfo.lightBox,
         imageInfo.heavyBox,
         imageInfo.lamp,
         imageInfo.closedTrashbox);
    var modelCreationView =
        new ModelCreationView(simCtrl, imageFilePaths, fnGetInitialModelPos, this, uiUtil);
    return new CtrlPanelView(simCtrl, cameraManualView, modelCreationView, uiUtil);
  }

  @Override
  public Actor createBoxCtrlView(Box model) {
    return new BoxCtrlView(model,  imageInfo.rotation, uiUtil);
  }

  @Override
  public Actor createLampCtrlView(Lamp model) {
    var imgFilePaths = new LampCtrlView.ImageFilePaths(
         imageInfo.rotation,
         imageInfo.changeLightAngle,
         imageInfo.changeLightLength,
         imageInfo.changeLightRadius);
    return new LampCtrlView(model, imgFilePaths, uiUtil);
  }

  @Override
  public RaspiCarCtrlView createRaspiCarCtrlView(RaspiCar model) {
    var imgFilePaths = new RaspiCarCtrlView.ImageFilePaths(
         imageInfo.rotation,
         imageInfo.keyW,
         imageInfo.keyA,
         imageInfo.keyS,
         imageInfo.keyD,
         imageInfo.keyF,
         imageInfo.raspicarMove,
         imageInfo.stopMoving,
         imageInfo.ruler,
         imageInfo.colorPicker);
    return new RaspiCarCtrlView(model, imgFilePaths, uiUtil);
  }

  @Override
  public Actor createModelCountView() {
    return new ModelCountView(fnGetModels, maxModels,  imageInfo.box, uiUtil);
  }

  @Override
  public VisTable createFpsCounterView() {
    var fpsCounterView = new FpsCounterView(graphics, uiUtil);
    fpsCounterView.left().top().setFillParent(true);
    return fpsCounterView;
  }

  @Override
  public Actor createCrosshair() {
    var size = new Vector2(5f * uiUtil.sclmm, 5f * uiUtil.sclmm);
    Container<VisImage> crosshair = new Container<>(uiUtil.createUiImage(imageInfo.sight, size));
    crosshair.setFillParent(true);
    return crosshair;
  }
}
