# Лабораторная работа №8 — вариант 10

Мобильное приложение Android на Java. Формула: `Y = (3*c + b/a) / (c*d/(b-d))`.

Приложение содержит два Activity, поля ввода EditText, вывод TextView, кнопки, CheckBox, выпадающий список Spinner, горизонтальные свайпы, графическую иконку и анимацию результата. Проверяются пустые и некорректные поля, деление на ноль и переполнение. Отрицательные числа и нулевое b допустимы по формуле, если выключен режим «Только положительные числа».

## Размещение проекта

Распакуйте архив в существующую папку TP. В корне архива находятся Lab8 и внешний .gitignore. Если ранее уже распаковали старый Lab8, сохраните свои изменения и удалите старую папку Lab8 перед распаковкой, чтобы не остались тесты и вложенный .gitignore. Не удаляйте остальные лабораторные. Внешний .gitignore заменяет исходный файл, который содержал только пустой комментарий-заглушку.

## Сборка APK без Android Studio (Windows)

1. Откройте командную строку CMD. Проверьте JDK:

   ```bat
   java -version
   javac -version
   ```

   Рекомендуется JDK 17 или 21. Если установлен только JRE либо несовместимая версия Java, установите JDK с https://adoptium.net/temurin/releases/ и укажите JAVA_HOME на его каталог. Например (замените путь на фактический):

   ```bat
   set "JAVA_HOME=C:\Java\jdk-17"
   set "PATH=%JAVA_HOME%\bin;%PATH%"
   ```

2. На https://developer.android.com/studio#command-line-tools-only скачайте архив Windows в разделе Command line tools only. Android Studio скачивать не требуется. Распакуйте его так, чтобы папки bin, lib и файлы source.properties, NOTICE.txt из внутренней папки cmdline-tools находились в C:\Android\Sdk\cmdline-tools\latest. Должен существовать файл:

   ```text
   C:\Android\Sdk\cmdline-tools\latest\bin\sdkmanager.bat
   ```

3. В той же CMD задайте путь к SDK, примите лицензии и установите необходимые пакеты (на запросы лицензий отвечайте y, если согласны):

   ```bat
   set "ANDROID_HOME=C:\Android\Sdk"
   "%ANDROID_HOME%\cmdline-tools\latest\bin\sdkmanager.bat" --sdk_root="%ANDROID_HOME%" --licenses
   "%ANDROID_HOME%\cmdline-tools\latest\bin\sdkmanager.bat" --sdk_root="%ANDROID_HOME%" "platforms;android-35" "build-tools;34.0.0" "platform-tools"
   ```

   Если открываете новую CMD, снова задайте ANDROID_HOME (или добавьте его в переменные среды Windows). SDK устанавливается вне репозитория TP. Если уже задан ANDROID_SDK_ROOT, он должен указывать на тот же SDK.

4. Перейдите в папку проекта (замените путь на свой):

   ```bat
   cd /d "D:\Projects\TP\Lab8"
   gradlew.bat assembleDebug
   ```

   Gradle Wrapper при первом запуске автоматически скачает свой JAR и Gradle 8.9. Затем Gradle загрузит Android Gradle Plugin 8.7.3 и остальные зависимости. Для первой сборки нужен интернет. Отдельно устанавливать Gradle не нужно. Если загрузка wrapper не удаётся, проверьте доступ к services.gradle.org и raw.githubusercontent.com, либо скачайте Gradle 8.9 с https://gradle.org/releases/, распакуйте его и запустите `gradle.bat assembleDebug` из папки Lab8 (через полный путь к bin\gradle.bat).

5. При успешной сборке (`BUILD SUCCESSFUL`) получите файл:

   ```text
   TP\Lab8\app\build\outputs\apk\debug\app-debug.apk
   ```

   APK уже подписан отладочным ключом. Приложение рассчитано на Android 7.0 (API 24) и новее.

## Установка на телефон

Можно просто перенести app-debug.apk на Android-телефон через USB или другим способом, открыть APK и разрешить установку из данного источника, если телефон запросит разрешение. USB-отладка для этого не требуется.

Альтернативный способ — через ADB. Включите параметры разработчика и отладку по USB, подключите телефон кабелем передачи данных, подтвердите запрос на телефоне и в CMD из Lab8 выполните:

```bat
"%ANDROID_HOME%\platform-tools\adb.exe" devices
"%ANDROID_HOME%\platform-tools\adb.exe" install -r "app\build\outputs\apk\debug\app-debug.apk"
```

Если устройство не отображается, проверьте кабель, режим USB и при необходимости установите USB-драйвер производителя телефона. Если статус unauthorized, подтвердите запрос на экране телефона. Если APK не обновляется из-за другой подписи, удалите предыдущую версию приложения (это удалит ее данные) или используйте прежний ключ подписи.

## Работа с приложением

Введите a, b, c, d и нажмите «Вычислить». Кнопка «Пример» заполняет поля, «Очистить» удаляет введенные значения. При a=2, b=6, c=3, d=2 результат равен 8. CheckBox управляют ограничением на положительные числа и отображением хода вычислений. Spinner задает 2, 4 или 6 знаков после запятой. Свайп по выделенной области влево открывает справку, вправо в справке возвращает на главный экран. Справку также можно открыть кнопкой.

## Документация

- https://developer.android.com/tools/sdkmanager
- https://developer.android.com/build/building-cmdline
- https://developer.android.com/build/releases/agp-8-7-0-release-notes
