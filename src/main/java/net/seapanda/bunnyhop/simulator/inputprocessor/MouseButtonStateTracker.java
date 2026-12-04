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

package net.seapanda.bunnyhop.simulator.inputprocessor;

import com.badlogic.gdx.InputAdapter;
import net.seapanda.bunnyhop.utility.reference.WritableBoolean;

/**
 * マウスのボタンが押されているかどうかを記録するクラス.
 *
 * @author K.Koike
 */
public class MouseButtonStateTracker extends InputAdapter {

  /** マウスのボタンが押されている場合 true が格納される. */
  private final WritableBoolean isMouseButtonPressed;

  /**
   * コンストラクタ.
   *
   * @param isMouseButtonPressed マウスのボタンが押されているかどうかの記録先
   */
  public MouseButtonStateTracker(WritableBoolean isMouseButtonPressed) {
    this.isMouseButtonPressed = isMouseButtonPressed;
  }

  @Override
  public boolean touchDown(int screenX, int screenY, int pointer, int button) {
    isMouseButtonPressed.set(true);
    return false;
  }

  @Override
  public boolean touchUp(int screenX, int screenY, int pointer, int button) {
    isMouseButtonPressed.set(false);
    return false;
  }
}
