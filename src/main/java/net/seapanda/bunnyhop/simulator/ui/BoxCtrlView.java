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

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.kotcrab.vis.ui.widget.VisSlider;
import com.kotcrab.vis.ui.widget.VisTable;
import java.nio.file.Path;
import net.seapanda.bunnyhop.simulator.model.Box;

/**
 * {@link Box} をコントロールする UI コンポーネントを持つ View.
 *
 * @author K.Koike
 */
public class BoxCtrlView extends VisTable {
  
  private float currentRotationVal = 0;

  /** コンストラクタ.
   *
   * @param model このコントロールビューで操作する {@link Box} オブジェクト
   * @param rotationImageFilePath 回転操作を示す画像のファイルパス
   * @param uiUtil UI 構築のためのユーティリティオブジェクト
   */
  public BoxCtrlView(Box model, Path rotationImageFilePath, UiUtil uiUtil) {
    addRotationSlider(rotationImageFilePath, model, uiUtil);
  }

  /** Yaw 軸周りに回転させるスライダを追加する. */
  private void addRotationSlider(Path rotationImageFilePath, Box model, UiUtil uiUtil) {
    var size = new Vector2(16f * uiUtil.sclmm, 8.47f * uiUtil.sclmm);
    this.add(uiUtil.createUiImage(rotationImageFilePath, size)).space(2 * uiUtil.sclmm);

    VisSlider slider = new VisSlider(0f, 60f, 1f, false);
    slider.setValue(slider.getMaxValue() / 2);
    currentRotationVal = slider.getValue();
    ChangeListener listener = new ChangeListener() {
      @Override
      public void changed(ChangeEvent event, Actor actor) {
        float angle = (currentRotationVal - slider.getValue()) * (360 / slider.getMaxValue());
        model.rotateEuler(angle, 0f, 0f);
        currentRotationVal = slider.getValue();
      }
    };
    slider.addListener(listener);
    this.add(slider).width(30f * uiUtil.sclmm);
  }
}
