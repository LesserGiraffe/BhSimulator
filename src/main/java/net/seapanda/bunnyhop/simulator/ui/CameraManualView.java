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
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.utils.Align;
import com.kotcrab.vis.ui.widget.CollapsibleWidget;
import com.kotcrab.vis.ui.widget.VisCheckBox;
import com.kotcrab.vis.ui.widget.VisImage;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisTable;
import java.nio.file.Path;
import net.seapanda.bunnyhop.simulator.common.TextDefs;

/**
 * 視点の操作方法を表示する UI コンポーネントを持つ View.
 *
 * @author K.Koike
 */
public class CameraManualView extends VisTable {
  
  /**
   * コンストラクタ.
   *
   * @param povCtrlImgFilePath 視点の操作方法を表す画像のファイルパス
   */
  public CameraManualView(Path povCtrlImgFilePath, UiUtil uiUtil) {
    VisCheckBox collapseButton = createCollapseButton(uiUtil);
    add(collapseButton).align(Align.topLeft);
    row();
    add(createCameraManual(collapseButton, povCtrlImgFilePath, uiUtil)).align(Align.topLeft);
    setBackgroundColor();
    pad(uiUtil.sclmm);

    addListener(event -> true);
    setTouchable(Touchable.enabled);
  }

  /** この UI コンポーネントの背景色を設定する. */
  private void setBackgroundColor() {
    var pixmap = new Pixmap(1, 1, Format.RGBA8888);
    pixmap.setColor(new Color(0, 0, 0, 1.0f));
    pixmap.fill();
    var sprite = new Sprite(new Texture(pixmap));
    var drawable = new SpriteDrawable(sprite);
    background(drawable);
  }

  /** 視点の操作方法をの表示/非表示を切り替えるボタンを作成する. */
  private VisCheckBox createCollapseButton(UiUtil uiUtil) {
    VisCheckBox collapseButton = new VisCheckBox("");
    VisLabel label = uiUtil.createLabel(
        TextDefs.CameraManual.moveViewPoint.get(), 13.2f * uiUtil.sclpt, Color.WHITE);
    collapseButton.add(label);
    return collapseButton;
  }

  /** 視点の操作方法を表示する UI コンポーネントを作成する. */
  private CollapsibleWidget createCameraManual(
      VisCheckBox collapseButton, Path povCtrlImgFilePath, UiUtil uiUtil) {
    var size = new Vector2(42.35f * uiUtil.sclmm, 53.57f * uiUtil.sclmm);
    VisImage manualImg = uiUtil.createUiImage(povCtrlImgFilePath, size);
    Table table = new Table();
    table.add(manualImg);
    CollapsibleWidget cw = new CollapsibleWidget(table);
    cw.setCollapsed(true);

    collapseButton.addListener(new ChangeListener() {
      @Override
      public void changed(ChangeEvent event, Actor actor) {
        cw.setCollapsed(!cw.isCollapsed());
      }
    });
    return cw;
  }
}
