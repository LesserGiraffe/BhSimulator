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

import static com.badlogic.gdx.scenes.scene2d.ui.SelectBox.SelectBoxScrollPane;
import static net.seapanda.bunnyhop.simulator.common.TextDefs.ObjCtrl.Color.black;
import static net.seapanda.bunnyhop.simulator.common.TextDefs.ObjCtrl.Color.blue;
import static net.seapanda.bunnyhop.simulator.common.TextDefs.ObjCtrl.Color.cyan;
import static net.seapanda.bunnyhop.simulator.common.TextDefs.ObjCtrl.Color.green;
import static net.seapanda.bunnyhop.simulator.common.TextDefs.ObjCtrl.Color.magenta;
import static net.seapanda.bunnyhop.simulator.common.TextDefs.ObjCtrl.Color.red;
import static net.seapanda.bunnyhop.simulator.common.TextDefs.ObjCtrl.Color.white;
import static net.seapanda.bunnyhop.simulator.common.TextDefs.ObjCtrl.Color.yellow;
import static net.seapanda.bunnyhop.simulator.common.TextDefs.ObjCtrl.RaspiCar.bothEyes;
import static net.seapanda.bunnyhop.simulator.common.TextDefs.ObjCtrl.RaspiCar.leftEye;
import static net.seapanda.bunnyhop.simulator.common.TextDefs.ObjCtrl.RaspiCar.moveSpeed;
import static net.seapanda.bunnyhop.simulator.common.TextDefs.ObjCtrl.RaspiCar.rightEye;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox.SelectBoxStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.kotcrab.vis.ui.widget.VisImage;
import com.kotcrab.vis.ui.widget.VisImageButton;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisSelectBox;
import com.kotcrab.vis.ui.widget.VisSlider;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextField;
import com.kotcrab.vis.ui.widget.VisTextField.VisTextFieldStyle;
import com.kotcrab.vis.ui.widget.spinner.IntSpinnerModel;
import com.kotcrab.vis.ui.widget.spinner.SimpleFloatSpinnerModel;
import com.kotcrab.vis.ui.widget.spinner.Spinner;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.seapanda.bunnyhop.simulator.common.TextDefs.ObjCtrl;
import net.seapanda.bunnyhop.simulator.model.RaspiCar;
import org.apache.commons.lang3.StringUtils;

/**
 * {@link RaspiCar} をコントロールする UI コンポーネントを持つ View.
 *
 * @author K.Koike
 */
public class RaspiCarCtrlView extends VisTable {

  private float currentRotationVal = 0;
  /** 現在選択されている移動速度レベル. */
  private int speedLevel = 8;
  /** 現在選択されている移動時間. (秒) */
  private float moveTime = 2f;
  /** このコントロールビューで操作する {@link RaspiCar} オブジェクト. */
  private final RaspiCar model;
  /** 目を選択する UI コンポーネント. */
  private VisSelectBox<EyeToSetFunc> eyeSelector;
  private final Map<Color, String> colorToName = Map.of(
      Color.BLACK, black.get(),
      Color.RED, red.get(),
      Color.GREEN, green.get(),
      Color.BLUE, blue.get(),
      Color.MAGENTA, magenta.get(),
      Color.CYAN, cyan.get(),
      Color.YELLOW, yellow.get(),
      Color.WHITE, white.get());

  /**
   * コンストラクタ.
   *
   * @param model このコントロールビューで操作する {@link RaspiCar} オブジェクト.
   * @param imgFilePaths UI が使用する画像ファイルのパスをまとめたオブジェクト
   * @param uiUtil UI 構築のためのユーティリティオブジェクト
   */
  public RaspiCarCtrlView(RaspiCar model, ImageFilePaths imgFilePaths, UiUtil uiUtil) {
    this.model = model;
    addRotationSlider(imgFilePaths.rotation(), uiUtil);
    row();
    addSpeedLevelSelector(uiUtil);
    row();
    addMoveTimeSelector(uiUtil);
    row();
    addMoveController(imgFilePaths, uiUtil);
    row();
    addDistanceRuler(imgFilePaths.ruler(), uiUtil);
    row();
    addColorPicker(imgFilePaths.colorPicker(), uiUtil);
    row();
    addEyeColorSelector(uiUtil);
  }

  /** Yaw 軸周りに回転させるスライダを追加する. */
  private void addRotationSlider(Path imgFilePath, UiUtil uiUtil) {
    var size = new Vector2(16f * uiUtil.sclmm, 8.47f * uiUtil.sclmm);
    this.add(uiUtil.createUiImage(imgFilePath, size)).space(2 * uiUtil.sclmm);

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

  /** 移動操作を行う UI コンポーネントを追加する. */
  private void addMoveController(ImageFilePaths imgFilePaths, UiUtil uiUtil) {
    var movePane = new VisTable();
    // 前進
    VisImageButton button = createMoveButton(model::moveForward, imgFilePaths.keyW(), uiUtil);
    movePane.add(button).colspan(3);
    movePane.row();
    // 左回転
    button = createMoveButton(model::turnLeft, imgFilePaths.keyA(), uiUtil);
    movePane.add(button);
    // RaspiCar 画像
    var size = new Vector2(25 * uiUtil.sclmm, 22f * uiUtil.sclmm);
    VisImage image = uiUtil.createUiImage(imgFilePaths.raspicarMove(), size);
    movePane.add(image).space(0.5f * uiUtil.sclmm);
    // 右回転
    button = createMoveButton(model::turnRight, imgFilePaths.keyD(), uiUtil);
    movePane.add(button);
    movePane.row();
    // 後退
    button = createMoveButton(model::moveBackward, imgFilePaths.keyS(), uiUtil);
    movePane.add("");
    movePane.add(button).top();
    // 停止
    VisTable stopController =
        createStopController(imgFilePaths.stopMoving(), imgFilePaths.keyF(), uiUtil);
    movePane.add(stopController).padTop(-5 * uiUtil.sclmm);
    // 移動操作を行う UI コンポーネントを親要素に追加
    this.add(movePane).space(2 * uiUtil.sclmm).colspan(2);
  }

  /** 移動ボタンを作成する. */
  private VisImageButton createMoveButton(
      BiConsumer<Float, Float> fnMove, Path imgFilePath, UiUtil uiUtil) {
    ChangeListener listener = new ChangeListener() {
      @Override
      public void changed(ChangeEvent event, Actor actor) {
        fnMove.accept((float) speedLevel, moveTime);
      }
    };
    var size = new Vector2(10.9f * uiUtil.sclmm, 10.9f * uiUtil.sclmm);
    return uiUtil.createUiButton(imgFilePath, size, 0.5f * uiUtil.sclmm, listener);
  }

  /**
   * 移動停止を行う UI 部品を作成する.
   *
   * @param stopMovingImgFilePath 移動の停止を示す画像のファイルパス
   * @param stopKeyFilePath 停止操作に使うキーを示す画像のファイルパス
   * @param uiUtil UI 構築のためのユーティリティオブジェクト
   */
  private VisTable createStopController(
      Path stopMovingImgFilePath, Path stopKeyFilePath, UiUtil uiUtil) {
    var stopPane = new VisTable();
    var size = new Vector2(10f * uiUtil.sclmm, 10f * uiUtil.sclmm);
    VisImage image = uiUtil.createUiImage(stopMovingImgFilePath, size);
    stopPane.add(image).padBottom(1 * uiUtil.sclmm);
    stopPane.row();

    ChangeListener listener = new ChangeListener() {
      @Override
      public void changed(ChangeEvent event, Actor actor) {
        model.stopMoving();
      }
    };
    size = new Vector2(10.9f * uiUtil.sclmm, 10.9f * uiUtil.sclmm);
    VisImageButton button =
        uiUtil.createUiButton(stopKeyFilePath, size, 0.5f * uiUtil.sclmm, listener);
    stopPane.add(button);
    return stopPane;
  }

  /** 移動速度選択コンポーネントを追加する. */
  private void addSpeedLevelSelector(UiUtil uiUtil) {
    VisLabel label =
        uiUtil.createLabel(moveSpeed.get(), 13.2f * uiUtil.sclpt, Color.WHITE);
    this.add(label);
    var intModel = new IntSpinnerModel(speedLevel, 1, 10);
    var speedSel = new Spinner("", intModel);
    speedSel.addListener(new ChangeListener() {
      @Override
      public void changed(ChangeEvent event, Actor actor) {
        speedLevel = intModel.getValue();  
      }
    });
    this.add(speedSel).space(2 * uiUtil.sclmm);
  }

  /** 移動時間選択コンポーネントを追加する. */
  private void addMoveTimeSelector(UiUtil uiUtil) {
    VisLabel label =
        uiUtil.createLabel(ObjCtrl.RaspiCar.moveTime.get(), 13.2f * uiUtil.sclpt, Color.WHITE);
    this.add(label);
    var floatModel = new SimpleFloatSpinnerModel(moveTime, 0.5f, 10f, 0.5f);
    var moveTimeSel = new Spinner("", floatModel);
    moveTimeSel.addListener(new ChangeListener() {
      @Override
      public void changed(ChangeEvent event, Actor actor) {
        moveTime = floatModel.getValue();  
      }
    });
    this.add(moveTimeSel).space(2 * uiUtil.sclmm);
  }

  /** 前方の障害物までの距離を測る UI コンポーネントを追加する. */
  private void addDistanceRuler(Path imgFilePath, UiUtil uiUtil) {
    VisTextField textField = new VisTextField("");
    textField.setDisabled(true);
    VisTextFieldStyle style = textField.getStyle();
    style.font = uiUtil.createFont("0123456789. cm", 13.2f * uiUtil.sclpt, Color.WHITE);
    style.disabledFontColor = Color.WHITE;
    textField.setStyle(style);

    ChangeListener listener = new ChangeListener() {
      @Override
      public void changed(ChangeEvent event, Actor actor) {
        float distance = model.measureDistance() * 100;
        textField.setText(new DecimalFormat("#.#").format(distance) + " cm");
      }
    };
    VisImageButton btn = uiUtil.createUiButton(
        imgFilePath, new Vector2(14f * uiUtil.sclmm, 8f * uiUtil.sclmm), uiUtil.sclmm, listener);
    this.add(btn).space(2f * uiUtil.sclmm);
    this.add(textField).width(25f * uiUtil.sclmm);
  }

  /** 目の色を選択する UI コンポーネントを追加する. */
  private void addEyeColorSelector(UiUtil uiUtil) {
    addEyeSelector(uiUtil);
    VisTable btnTable = new VisTable();
    Color[] colors = { Color.RED, Color.GREEN, Color.BLUE, Color.CYAN };
    for (var color : colors) {
      btnTable.add(createLightColorButton(color, uiUtil)).space(uiUtil.sclmm);
    }
    btnTable.row();
    colors = new Color[] { Color.MAGENTA, Color.YELLOW, Color.WHITE, Color.BLACK };
    for (var color : colors) {
      btnTable.add(createLightColorButton(color, uiUtil)).space(uiUtil.sclmm);
    }
    this.add(btnTable);
  }

  private void addEyeSelector(UiUtil uiUtil) {
    eyeSelector = new VisSelectBox<>();
    makeScrollable(eyeSelector.getScrollPane());
    String[] eyeNames = {
        bothEyes.get(),
        rightEye.get(),
        leftEye.get(),
    };
    eyeSelector.setItems(
      new EyeToSetFunc(eyeNames[0], model::setBothEyesColor),
      new EyeToSetFunc(eyeNames[1], model::setRightEyeColor),
      new EyeToSetFunc(eyeNames[2], model::setLeftEyeColor));
    var style = new SelectBoxStyle(eyeSelector.getStyle());
    style.font = uiUtil.createFont(StringUtils.join(eyeNames), 13.2f * uiUtil.sclpt, Color.WHITE);
    style.listStyle.font = style.font;
    eyeSelector.setStyle(style);
    this.add(eyeSelector).space(2f * uiUtil.sclmm);
  }

  /** {@code scrollPane} がマウススクロールでスクロールするようにする. */
  private static void makeScrollable(SelectBoxScrollPane<?> scrollPane) {
    scrollPane.setFadeScrollBars(false);
    scrollPane.setTouchable(Touchable.childrenOnly);
    scrollPane.setFlickScroll(false);
    var listener = new InputListener() {
      @Override
      public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
        scrollPane.getStage().setScrollFocus(scrollPane);
      }

      @Override
      public boolean scrolled(InputEvent event, float x, float y, float amountX, float amountY) {
        return !scrollPane.isScrollY();
      }

      @Override
      public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
        scrollPane.getStage().setScrollFocus(null);
      }
    };
    scrollPane.addListener(listener);
  }

  /** 目の色を選択するボタンを追加する. */
  private VisImageButton createLightColorButton(Color color, UiUtil uiUtil) {
    var pixmap = new Pixmap(1, 1, Format.RGBA8888);
    pixmap.setColor(color);
    pixmap.fill();
    var sprite = new Sprite(new Texture(pixmap));
    sprite.setSize(5f * uiUtil.sclmm, 5f * uiUtil.sclmm);
    var drawable = new SpriteDrawable(sprite);
    VisImageButton btn = new VisImageButton(drawable);
    btn.pad(uiUtil.sclmm);
    ChangeListener listener = new ChangeListener() {
      @Override
      public void changed(ChangeEvent event, Actor actor) {
        var col = color.equals(Color.BLACK) ? null : color;
        eyeSelector.getSelected().fnSetEyeColor.accept(col);
      }
    };
    btn.addListener(listener);
    return btn;
  }

  /** 色センサの値を取得する UI コンポーネントを追加する. */
  private void addColorPicker(Path imgFilePath, UiUtil uiUtil) {
    VisTextField textField = new VisTextField("");
    textField.setDisabled(true);
    var style = new VisTextFieldStyle(textField.getStyle());
    style.disabledFontColor = Color.WHITE;
    String colorChars = StringUtils.join(colorToName.values().toArray(new String[0]));
    style.font = uiUtil.createFont(colorChars, 13.2f * uiUtil.sclpt, Color.WHITE);
    textField.setStyle(style);

    ChangeListener listener = new ChangeListener() {
      @Override
      public void changed(ChangeEvent event, Actor actor) {
        String colorName = colorToName.getOrDefault(model.detectColor(), "");
        textField.setText(colorName);
      }
    };
    VisImageButton btn = uiUtil.createUiButton(
        imgFilePath, new Vector2(9f * uiUtil.sclmm, 9f * uiUtil.sclmm), uiUtil.sclmm, listener);
    this.add(btn).space(2 * uiUtil.sclmm);
    this.add(textField).width(25 * uiUtil.sclmm);
  }

  /** {@code keycode} に応じて {@link RaspiCar} を操作する. */
  public boolean keyDown(int keycode)  {
    if (keycode == Keys.W) {
      model.moveForward((float) speedLevel, moveTime);
      return true;
    } else if (keycode == Keys.S) {
      model.moveBackward((float) speedLevel, moveTime);
      return true;
    } else if (keycode == Keys.D) {
      model.turnRight((float) speedLevel, moveTime);
      return true;
    } else if (keycode == Keys.A) {
      model.turnLeft((float) speedLevel, moveTime);
      return true;
    } else if (keycode == Keys.F) {
      model.stopMoving();
      return true;
    }
    return false;
  }

  record EyeToSetFunc(String eyeName, Consumer<Color> fnSetEyeColor) {
    @Override
    public String toString() {
      return eyeName;
    }
  }

  /**
   * UI が使用する画像のファイルパスを格納するレコード.
   *
   * @param rotation 回転操作を示す画像のファイルパス
   * @param keyW 前進操作に使う W キーを示す画像のファイルパス
   * @param keyA 左回転操作に使う A キーを示す画像のファイルパス
   * @param keyS 後退操作に使う S キーを示す画像のファイルパス
   * @param keyD 右回転操作に使う D キーを示す画像のファイルパス
   * @param keyF 停止操作に使う F キーを示す画像のファイルパス
   * @param raspicarMove 移動操作を示す画像のファイルパス
   * @param stopMoving 移動の停止を示す画像のファイルパス
   * @param ruler 前方の障害物までの距離の計測を示す画像のファイルパス
   * @param colorPicker 色センサの値の取得を示す画像のファイルパス
   */
  public record ImageFilePaths(
      Path rotation,
      Path keyW,
      Path keyA,
      Path keyS,
      Path keyD,
      Path keyF,
      Path raspicarMove,
      Path stopMoving,
      Path ruler,
      Path colorPicker) {}
}
