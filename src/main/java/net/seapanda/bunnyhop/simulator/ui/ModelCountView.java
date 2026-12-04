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

package net.seapanda.bunnyhop.simulator.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.kotcrab.vis.ui.widget.VisTable;
import java.nio.file.Path;
import java.util.function.Supplier;

/** 3D モデルの個数を表示する View. */
public class ModelCountView extends VisTable {

  /** シミュレーション空間の 3D モデルの個数を取得する関数. */
  private final Supplier<? extends Integer> fnGetNumModels;
  /** シミュレーション空間に存在可能な 3D モデルの最大個数. */
  private final int maxModels;
  /** [現在の 3D モデルの個数 / 3D モデルの最大数] を示すラベル. */
  private Label labelOfNumObjects;

  /**
   * コンストラクタ.
   *
   * @param fnGetNumModels シミュレーション空間の 3D モデルの個数を取得する関数
   * @param maxModels シミュレーション空間に存在可能な 3D モデルの最大個数
   * @param imgFilePath UI が 3D モデルの個数を示していることを表す画像
   * @param uiUtil UI 構築のためのユーティリティオブジェクト
   */
  public ModelCountView(
      Supplier<? extends Integer> fnGetNumModels, int maxModels, Path imgFilePath, UiUtil uiUtil) {
    this.fnGetNumModels = fnGetNumModels;
    this.maxModels = maxModels;
    addImage(imgFilePath, uiUtil);
    addLabel(uiUtil);
    this.pad(2 * uiUtil.sclmm);
  }

  private void addImage(Path imgFilePath, UiUtil uiUtil) {
    var size = new Vector2(12.7f * uiUtil.sclmm, 13.48f * uiUtil.sclmm);
    this.add(uiUtil.createUiImage(imgFilePath, size)).space(2 * uiUtil.sclmm);
  }

  private void addLabel(UiUtil uiUtil) {
    labelOfNumObjects = this.add("").getActor();
    LabelStyle style = new LabelStyle(labelOfNumObjects.getStyle());
    style.font = uiUtil.createFont(" 0123456789/", 15 * uiUtil.sclpt, Color.WHITE);
    labelOfNumObjects.setStyle(style);
  }

  @Override
  public void draw(Batch batch, float parentAlpha) {
    var numModelsStr = fnGetNumModels.get() + " / " + maxModels;
    labelOfNumObjects.setText(numModelsStr);
    super.draw(batch, parentAlpha);
  }
}
