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
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import java.util.List;
import net.seapanda.bunnyhop.simulator.SimulatorCtrl;
import net.seapanda.bunnyhop.simulator.model.interfaces.Model;
import net.seapanda.bunnyhop.simulator.model.interfaces.ViewProvider;

/**
 * シミュレータの操作 UI をまとめた View.
 *
 * <p>視点の操作方法, 3D モデルの生成と削除を行う UI コンポーネント,
 * および選択中の 3D モデルを操作する UI コンポーネントを縦に並べて表示する.
 *
 * @author K.Koike
 */
public class CtrlPanelView extends VerticalGroup {

  private final SimulatorCtrl simCtrl;
  /** 選択されたモデルの UI View を子に持つ UI View. */
  private final Container<Actor> viewOfSelectedModel = new Container<>();

  /**
   * コンストラクタ.
   *
   * @param simCtrl 3D モデルの選択状態を取得するオブジェクト
   * @param cameraManualView カメラの操作を表示するビュー
   * @param modelCreationView 3D モデルの作成および削除機能を表示するビュー
   * @param uiUtil UI 構築のためのユーティリティオブジェクト
   */
  public CtrlPanelView(
      SimulatorCtrl simCtrl, Actor cameraManualView, Actor modelCreationView, UiUtil uiUtil) {
    space(2 * uiUtil.sclmm);
    top().right();
    columnRight();
    this.simCtrl = simCtrl;
    addActor(cameraManualView);
    addActor(modelCreationView);
    addActor(viewOfSelectedModel);
    // Container#background はパディングを上書きするので, パディングの設定より先に呼ぶ.
    setBackgroundColorTo(viewOfSelectedModel);
    viewOfSelectedModel.pad(2 * uiUtil.sclmm);
    ClickListener listener = new ClickListener() {
      @Override
      public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
        return true;
      }
    };
    viewOfSelectedModel.addListener(listener);
    viewOfSelectedModel.setTouchable(Touchable.enabled);
  }

  /** 引数の {@code container} に背景色を設定する. */
  private void setBackgroundColorTo(Container<Actor> container) {
    var pixmap = new Pixmap(1, 1, Format.RGBA8888);
    pixmap.setColor(new Color(0, 0, 0, 1.0f));
    pixmap.fill();
    var sprite = new Sprite(new Texture(pixmap));
    container.background(new SpriteDrawable(sprite));
  }

  @Override
  public void draw(Batch batch, float parentAlpha) {
    setUiViewOfLastSelectedModel();
    super.draw(batch, parentAlpha);
  }

  /** 最後に選択されたオブジェクトの UI View をこの UI View に追加する. */
  private void setUiViewOfLastSelectedModel() {
    List<Model> selectedModels = simCtrl.getSelectedModels();
    if (selectedModels.isEmpty()) {
      viewOfSelectedModel.setVisible(false);
      viewOfSelectedModel.setLayoutEnabled(true);
      viewOfSelectedModel.setActor(null);
      return;
    }
    Model lastSelected = selectedModels.getLast();
    if (lastSelected instanceof ViewProvider provider && provider.getView().isPresent()) {
      viewOfSelectedModel.setVisible(true);
      viewOfSelectedModel.setLayoutEnabled(true);
      viewOfSelectedModel.setActor(provider.getView().get());
    } else {
      viewOfSelectedModel.setVisible(false);
      viewOfSelectedModel.setLayoutEnabled(true);
      viewOfSelectedModel.setActor(null);
    }
  }
}
