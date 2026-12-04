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

import com.badlogic.gdx.math.Vector3;
import java.util.List;
import java.util.Optional;
import net.seapanda.bunnyhop.simulator.geometry.RayTestHelper;
import net.seapanda.bunnyhop.simulator.model.Box;
import net.seapanda.bunnyhop.simulator.model.Lamp;
import net.seapanda.bunnyhop.simulator.model.ModelReflection;
import net.seapanda.bunnyhop.simulator.model.interfaces.Model;
import net.seapanda.bunnyhop.simulator.model.interfaces.ModelReflectionProvider;
import net.seapanda.bunnyhop.simulator.ui.ViewFactory;

/**
 * シミュレーション空間の 3D モデルを操作する機能を規定したインタフェース.
 *
 * @author K.Koike
 */
public interface SimulatorCtrl {

  /**
   * 箱の 3D モデルを作成する.
   *
   * @param pos 作成する箱の初期位置
   * @param isHeavy 重い箱を作成する場合 true
   * @param factory {@link Box} のビューを作成するためのファクトリオブジェクト
   * @return 作成されたモデル.  作成に失敗した場合は empty.
   */
  Optional<Box> createBox(Vector3 pos, boolean isHeavy, ViewFactory factory);

  /**
   * 電灯の 3D モデルを作成する.
   *
   * @param pos 作成する電灯の初期位置
   * @param factory {@link Box} のビューを作成するためのファクトリオブジェクト
   * @return 作成されたモデル.  作成に失敗した場合は empty.
   */
  Optional<Lamp> createLamp(Vector3 pos, ViewFactory factory);

  /** {@code provider} で指定した 3D モデルの {@link ModelReflection} を作成して返す. */
  ModelReflection createObjectReflection(ModelReflectionProvider provider);

  /**
   * 引数で選択した 3D モデルをシミュレーション空間から削除する.
   *
   * @param model 削除するモデル
   * @return 削除が完了した場合 true.
   *         削除できない 3D モデルを指定した場合や, モデルの削除を受け付けない状態で呼ばれた場合 false が返ることがある.
   */
  boolean deleteModel(Model model);

  /**
   * 選択中の 3D モデルを選択された順に格納したリストを返す.
   *
   * @return 選択中の 3D モデルのリスト.
   */
  List<Model> getSelectedModels();

  /** シミュレーション空間上での ray test を行うためのオブジェクトを取得する. */
  RayTestHelper getRayTestHelper();
}
