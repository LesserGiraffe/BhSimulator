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

package net.seapanda.bunnyhop.simulator.model.interfaces;

import com.badlogic.gdx.scenes.scene2d.Actor;
import java.util.Optional;

/**
 * UI を持つことを示すインタフェース.
 *
 * @author K.Koike
 */
public interface ViewProvider {

  /**
   * このオブジェクトが持つ UI 要素を取得する.
   *
   * <p>UI 要素が存在しない場合は empty を返す.
   */
  Optional<? extends Actor> getView();
}
