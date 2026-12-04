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
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.kotcrab.vis.ui.widget.VisImageButton;
import com.kotcrab.vis.ui.widget.VisTable;
import java.nio.file.Path;
import java.util.function.Supplier;
import net.seapanda.bunnyhop.simulator.SimulatorCtrl;
import net.seapanda.bunnyhop.simulator.model.Box;
import net.seapanda.bunnyhop.simulator.model.Lamp;
import net.seapanda.bunnyhop.simulator.model.interfaces.Model;

/**
 * 3D モデルの生成と削除を行う UI コンポーネントを持つ View.
 *
 * @author K.Koike
 */
public class ModelCreationView extends VisTable {

  /**
   * コンストラクタ.
   *
   * @param simCtrl 3D モデルの生成と削除を行うオブジェクト
   * @param imgFilePaths UI が使用する画像ファイルのパスをまとめたオブジェクト
   * @param fnGetInitialModelPos モデルの初期位置を取得する関数
   * @param factory 3D モデルのビューを作成するためのファクトリオブジェクト
   * @param uiUtil UI 構築のためのユーティリティオブジェクト
   */
  public ModelCreationView(
      SimulatorCtrl simCtrl,
      ImageFilePaths imgFilePaths,
      Supplier<? extends Vector3> fnGetInitialModelPos,
      ViewFactory factory,
      UiUtil uiUtil) {
    top().right();
    pad(2 * uiUtil.sclmm);
    setBackgroundColor();

    VisImageButton button = createBoxButton(
        simCtrl, imgFilePaths.lightBox(), false, fnGetInitialModelPos, factory, uiUtil);
    add(button).space(2 * uiUtil.sclmm);

    button = createBoxButton(
        simCtrl, imgFilePaths.heavyBox(), true, fnGetInitialModelPos, factory, uiUtil);
    add(button).space(2 * uiUtil.sclmm);
    row();

    button = createLampButton(simCtrl, imgFilePaths.lamp(), fnGetInitialModelPos, factory, uiUtil);
    add(button).space(2 * uiUtil.sclmm);

    button = createDeleteButton(simCtrl, imgFilePaths.closedTrashbox(), uiUtil);
    add(button).space(2 * uiUtil.sclmm);
    row();

    addListener(event -> true);
    setTouchable(Touchable.enabled);
  }

  /** この UI コンポーネントの背景色を設定する. */
  private void setBackgroundColor() {
    var pixmap = new Pixmap(1, 1, Format.RGBA8888);
    pixmap.setColor(new Color(0, 0, 0, 1.0f));
    pixmap.fill();
    var sprite = new Sprite(new Texture(pixmap));
    background(new SpriteDrawable(sprite));
  }

  /** 選択中の 3D モデルを削除するボタンを作成する. */
  private VisImageButton createDeleteButton(
      SimulatorCtrl simCtrl, Path imgFilePath, UiUtil uiUtil) {
    var size = new Vector2(11 * uiUtil.sclmm, 16 * uiUtil.sclmm);
    ChangeListener listener = new ChangeListener() {
      @Override
      public void changed(ChangeEvent event, Actor actor) {
        simCtrl.getSelectedModels().forEach(simCtrl::deleteModel);
      }
    };
    return uiUtil.createUiButton(imgFilePath, size, 0.5f * uiUtil.sclmm, listener);
  }

  /**
   * 箱を作成するボタンを作成する.
   *
   * @param isHeavy 重い箱を作成するボタンを作る場合 true
   */
  private VisImageButton createBoxButton(
      SimulatorCtrl simCtrl,
      Path imgFilePath,
      boolean isHeavy,
      Supplier<? extends Vector3> fnGetInitialModelPos,
      ViewFactory factory,
      UiUtil uiUtil) {
    var size = new Vector2(12 * uiUtil.sclmm, 12.5f * uiUtil.sclmm);
    ChangeListener listener = new ChangeListener() {
      @Override
      public void changed(ChangeEvent event, Actor actor) {
        simCtrl.getSelectedModels().forEach(Model::deselect);
        simCtrl.createBox(fnGetInitialModelPos.get(), isHeavy, factory).ifPresent(Box::select);
      }
    };
    return uiUtil.createUiButton(imgFilePath, size, 0.5f * uiUtil.sclmm, listener);
  }

  /** ランプを作成するボタンを作成する. */
  private VisImageButton createLampButton(
      SimulatorCtrl simCtrl,
      Path imgFilePath,
      Supplier<? extends Vector3> fnGetInitialModelPos,
      ViewFactory factory,
      UiUtil uiUtil) {
    var size = new Vector2(12 * uiUtil.sclmm, 12 * uiUtil.sclmm);
    ChangeListener listener = new ChangeListener() {
      @Override
      public void changed(ChangeEvent event, Actor actor) {
        simCtrl.getSelectedModels().forEach(Model::deselect);
        simCtrl.createLamp(fnGetInitialModelPos.get(), factory).ifPresent(Lamp::select);
      }
    };
    return uiUtil.createUiButton(imgFilePath, size, 0.5f * uiUtil.sclmm, listener);
  }

  /**
   * UI が使用する画像のファイルパスを格納するレコード.
   *
   * @param lightBox 軽い箱の生成を示す画像のファイルパス
   * @param heavyBox 重い箱の生成を示す画像のファイルパス
   * @param lamp 電灯の生成を示す画像のファイルパス
   * @param closedTrashbox 選択中の 3D モデルの削除を示す画像のファイルパス
   */
  public record ImageFilePaths(Path lightBox, Path heavyBox, Path lamp, Path closedTrashbox) {}
}
