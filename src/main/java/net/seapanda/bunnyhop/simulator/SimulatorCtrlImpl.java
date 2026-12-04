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
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.SequencedSet;
import java.util.function.Consumer;
import net.seapanda.bunnyhop.simulator.geometry.RayTestHelper;
import net.seapanda.bunnyhop.simulator.model.Box;
import net.seapanda.bunnyhop.simulator.model.Lamp;
import net.seapanda.bunnyhop.simulator.model.ModelReflection;
import net.seapanda.bunnyhop.simulator.model.RaspiCar;
import net.seapanda.bunnyhop.simulator.model.interfaces.Model;
import net.seapanda.bunnyhop.simulator.model.interfaces.Model.ModelSelectionEvent;
import net.seapanda.bunnyhop.simulator.model.interfaces.ModelReflectionProvider;
import net.seapanda.bunnyhop.simulator.ui.ViewFactory;


/**
 * シミュレーション空間の 3D モデルを操作する機能を提供するクラス.
 *
 * @author K.Koike
 */
class SimulatorCtrlImpl implements SimulatorCtrl {

  private final ModelManager modelManager;
  private final SequencedSet<Model> selectedModels;
  private final Consumer<ModelSelectionEvent> onModelSelStateChanged =
      this::onModelSelectionStateChanged;

  /**
   * コンストラクタ.
   *
   * @param modelManager シミュレーション空間の 3D モデルを管理するオブジェクト
   */
  SimulatorCtrlImpl(ModelManager modelManager) {
    this.modelManager = modelManager;
    this.selectedModels = new LinkedHashSet<>();
    modelManager.getRaspiCar()
        .getCallbackRegistry().getOnSelectionStateChanged().add(onModelSelStateChanged);
    modelManager.getStage()
        .getCallbackRegistry().getOnSelectionStateChanged().add(onModelSelStateChanged);
  }

  @Override
  public boolean deleteModel(Model model) {
    if (model instanceof RaspiCar) {
      return false;
    }
    model.deselect();
    model.getCallbackRegistry().getOnSelectionStateChanged().remove(onModelSelStateChanged);
    modelManager.delete(model);
    return true;
  }

  @Override
  public Optional<Lamp> createLamp(Vector3 pos, ViewFactory factory) {
    try {
      Lamp lamp = modelManager.createLamp(pos, factory);
      lamp.getCallbackRegistry().getOnSelectionStateChanged().add(onModelSelStateChanged);
      return Optional.of(lamp);
    } catch (ModelManager.MaxObjectsExceededException e) {
      return Optional.empty();
    }
  }

  @Override
  public Optional<Box> createBox(Vector3 pos, boolean isHeavy, ViewFactory factory) {
    try {
      Box box = modelManager.createBox(pos, isHeavy, factory);
      box.getCallbackRegistry().getOnSelectionStateChanged().add(onModelSelStateChanged);
      return Optional.of(box);
    } catch (ModelManager.MaxObjectsExceededException e) {
      return Optional.empty();
    }
  }

  @Override
  public ModelReflection createObjectReflection(ModelReflectionProvider provider) {
    return modelManager.createObjectReflection(provider);
  }

  @Override
  public List<Model> getSelectedModels() {
    return new ArrayList<>(selectedModels);
  }

  @Override
  public RayTestHelper getRayTestHelper() {
    return modelManager.getRayTestHelper();
  }

  private void onModelSelectionStateChanged(ModelSelectionEvent event) {
    if (event.isSelected()) {
      selectedModels.add(event.model());
    } else {
      selectedModels.remove(event.model());
    }
  }
}
