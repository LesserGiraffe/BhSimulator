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

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import net.seapanda.bunnyhop.utility.serialization.PathTypeAdapter;

/**
 * マニフェストファイルに記述された, シミュレータが使用する各種ファイルおよびディレクトリの絶対パスを格納するクラス.
 *
 * @author K.Koike
 */
public class SimulatorManifest {

  private static final Path initPath = Path.of("");

  public final Assets assets;
  public final Locales locales;

  /** コンストラクタ (デシリアライズ用). */
  private SimulatorManifest() {
    assets = new Assets();
    locales = new Locales();
  }

  /** シミュレータが使用するアセットファイルのパスをまとめたクラス. */
  public static class Assets {

    final Image image;
    final Model model;

    /** コンストラクタ (デシリアライズ用). */
    private Assets() {
      image = new Image();
      model = new Model();
    }

    /** シミュレータが使用する画像ファイルのパスをまとめたクラス. */
    static class Image {
      final Path box;
      final Path changeLightAngle;
      final Path changeLightLength;
      final Path changeLightRadius;
      final Path closedTrashbox;
      final Path colorPicker;
      final Path heavyBox;
      final Path keyA;
      final Path keyD;
      final Path keyF;
      final Path keyS;
      final Path keyW;
      final Path lamp;
      final Path lightBox;
      final Path povCtrl;
      final Path raspicarMove;
      final Path rotation;
      final Path ruler;
      final Path sight;
      final Path stopMoving;

      /** コンストラクタ (デシリアライズ用). */
      private Image() {
        box = initPath;
        changeLightAngle = initPath;
        changeLightLength = initPath;
        changeLightRadius = initPath;
        closedTrashbox = initPath;
        colorPicker = initPath;
        heavyBox = initPath;
        keyA = initPath;
        keyD = initPath;
        keyF = initPath;
        keyS = initPath;
        keyW = initPath;
        lamp = initPath;
        lightBox = initPath;
        povCtrl = initPath;
        raspicarMove = initPath;
        rotation = initPath;
        ruler = initPath;
        sight = initPath;
        stopMoving = initPath;
      }
    }

    /** シミュレータが使用する 3D モデルファイルのパスをまとめたクラス. */
    static class Model {
      Path lightBox;
      Path heavyBox;
      Path lamp;
      Path raspiCar;
      Path stage;

      /** コンストラクタ (デシリアライズ用). */
      private Model() {
        heavyBox = initPath;
        lamp = initPath;
        lightBox = initPath;
        raspiCar = initPath;
        stage = initPath;
      }
    }
  }

  /** ローカライズに関するファイルおよびディレクトリのパスをまとめたクラス. */
  public static class Locales {
    /** 言語ファイル格納するディレクトリのパス. */
    public final Path dir;
    /** フォントファイルの名前. */
    final String fontFileName;
    /** 言語ファイルの名前. */
    public final String messageFileName;

    /** コンストラクタ (デシリアライズ用). */
    private Locales() {
      dir = initPath;
      fontFileName = "";
      messageFileName = "";
    }
  }

  /**
   * {@code filePath} が指すマニフェストファイルを読み込み, {@link SimulatorManifest} を作成する.
   *
   * <p>マニフェストファイルに記述された各パスは, {@code filePath} の親ディレクトリを先頭に付けた
   * 絶対パスに変換して格納する.
   *
   * @param filePath マニフェストファイルのパス
   * @return 作成した {@link SimulatorManifest}
   * @throws IOException マニフェストファイルの読み込みに失敗した場合
   */
  public static SimulatorManifest create(Path filePath) throws IOException {
    Path basePath = filePath.toAbsolutePath().getParent();
    Gson gson = new GsonBuilder()
        .registerTypeAdapter(Path.class, new PathTypeAdapter(basePath))
        .create();
    try (var jr = gson.newJsonReader(new FileReader(filePath.toString()))) {
      return gson.fromJson(jr, SimulatorManifest.class);
    }
  }
}
