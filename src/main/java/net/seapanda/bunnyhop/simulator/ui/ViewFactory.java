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

import com.badlogic.gdx.scenes.scene2d.Actor;
import net.seapanda.bunnyhop.simulator.model.Box;
import net.seapanda.bunnyhop.simulator.model.Lamp;
import net.seapanda.bunnyhop.simulator.model.RaspiCar;


/**
 * シミュレータの UI コンポーネントを作成する機能を規定したインタフェース.
 *
 * @author K.Koike
 */
public interface ViewFactory {

  /** シミュレータの操作 UI をまとめた UI コンポーネントを作成する. */
  Actor createCtrlPaneView();

  /**
   * {@link Box} をコントロールする UI コンポーネントを作成する.
   *
   * @param model UI コンポーネントが操作する 3D モデル.
   */
  Actor createBoxCtrlView(Box model);

  /**
   * {@link Lamp} をコントロールする UI コンポーネントを作成する.
   *
   * @param model UI コンポーネントが操作する 3D モデル.
   */
  Actor createLampCtrlView(Lamp model);

  /**
   * {@link RaspiCar} をコントロールする UI コンポーネントを作成する.
   *
   * @param model UI コンポーネントが操作する 3D モデル.
   */
  RaspiCarCtrlView createRaspiCarCtrlView(RaspiCar model);

  /** 3D モデルの個数を表示する UI コンポーネントを作成する. */
  Actor createModelCountView();

  /** FPS を表示する UI コンポーネントを作成する. */
  Actor createFpsCounterView();

  /** クロスヘアを描画する UI コンポーネントを作成する. */
  Actor createCrosshair();
}
