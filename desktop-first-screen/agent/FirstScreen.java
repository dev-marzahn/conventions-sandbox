import java.awt.Component;
import java.awt.Container;
import java.awt.EventQueue;
import java.awt.Window;
import java.lang.instrument.Instrumentation;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.FutureTask;
import java.util.stream.Stream;

public final class FirstScreen {
  private static final String LAYER = "org.jetbrains.skiko.SkiaLayer";
  private static final long PAUSE_MILLIS = 100;

  private FirstScreen() {}

  public static void premain(String signalFile, Instrumentation instrumentation) {
    long started = System.nanoTime();
    Thread watcher = new Thread(() -> watch(Path.of(signalFile), instrumentation, started), "first-screen");
    watcher.setDaemon(true);
    watcher.start();
  }

  private static void watch(Path signalFile, Instrumentation instrumentation, long started) {
    try {
      Class<?> layerType = awaitLayerType(instrumentation);
      String screen = awaitFirstScreen(layerType);
      long millis = (System.nanoTime() - started) / 1_000_000;
      Path unfinished = signalFile.resolveSibling(signalFile.getFileName() + ".part");
      Files.writeString(unfinished, screen + " after " + millis + " ms\n");
      Files.move(unfinished, signalFile, StandardCopyOption.ATOMIC_MOVE);
    } catch (Exception | LinkageError failure) {
      System.err.println("first-screen: the check itself failed: " + failure);
      failure.printStackTrace();
    }
  }

  private static Class<?> awaitLayerType(Instrumentation instrumentation) throws InterruptedException {
    while (true) {
      Optional<Class<?>> loaded = Stream.<Class<?>>of(instrumentation.getAllLoadedClasses())
          .filter(type -> type.getName().equals(LAYER))
          .findFirst();
      if (loaded.isPresent()) return loaded.get();
      Thread.sleep(PAUSE_MILLIS);
    }
  }

  private static String awaitFirstScreen(Class<?> layerType) throws Exception {
    while (true) {
      FutureTask<Optional<String>> look = new FutureTask<>(() -> firstScreen(layerType));
      EventQueue.invokeLater(look);
      Optional<String> screen = look.get();
      if (screen.isPresent()) return screen.get();
      Thread.sleep(PAUSE_MILLIS);
    }
  }

  private static Optional<String> firstScreen(Class<?> layerType) throws Exception {
    for (Window window : Window.getWindows()) {
      Optional<String> screen = window.isShowing() ? drawnIn(window, layerType) : Optional.empty();
      if (screen.isPresent()) return screen;
    }
    return Optional.empty();
  }

  private static Optional<String> drawnIn(Component component, Class<?> layerType) throws Exception {
    if (layerType.isInstance(component)) return drawnOn(component, layerType);
    if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        Optional<String> screen = drawnIn(child, layerType);
        if (screen.isPresent()) return screen;
      }
    }
    return Optional.empty();
  }

  private static Optional<String> drawnOn(Component layer, Class<?> layerType) throws Exception {
    try (AutoCloseable bitmap = (AutoCloseable) layerType.getMethod("screenshot").invoke(layer)) {
      if (bitmap == null) return Optional.empty();
      long colours = colours(pixels(bitmap));
      return colours > 1
          ? Optional.of(colours + " colours on " + layer.getWidth() + "x" + layer.getHeight())
          : Optional.empty();
    }
  }

  private static byte[] pixels(Object bitmap) throws ReflectiveOperationException {
    Class<?> type = bitmap.getClass();
    Object info = type.getMethod("getImageInfo").invoke(bitmap);
    Object rowBytes = type.getMethod("getRowBytes").invoke(bitmap);
    return (byte[]) type.getMethod("readPixels", info.getClass(), int.class, int.class, int.class)
        .invoke(bitmap, info, rowBytes, 0, 0);
  }

  private static long colours(byte[] pixels) {
    int[] values = new int[pixels.length / Integer.BYTES];
    ByteBuffer.wrap(pixels).asIntBuffer().get(values);
    return Arrays.stream(values).distinct().count();
  }
}
