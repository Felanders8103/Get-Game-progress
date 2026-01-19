import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class Main {
    public static void main(String[] args) {

        openZip("D:\\Games\\savegames\\zip.zip", "D:\\Games\\savegames");
        System.out.println(openProgress("D:\\Games\\savegames\\save2.dat"));
    }

    public static void saveGame(String path, GameProgress save) {
        try (FileOutputStream fos = new FileOutputStream(path);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(save);
        } catch (Exception e) {
            System.out.println("Ошибка при записи сохранения: " + e.getMessage());
        }
    }

    public static void zipFiles(String path, List<String> progress) {
        try (ZipOutputStream zout = new ZipOutputStream(new FileOutputStream(path))) {
            for (String save : progress) {
                File fileToZip = new File(save);
                try (FileInputStream fis = new FileInputStream(fileToZip)) {
                    ZipEntry entry = new ZipEntry(fileToZip.getName());
                    zout.putNextEntry(entry);
                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = fis.read(buffer)) >= 0) {
                        zout.write(buffer, 0, length);
                    }
                    zout.closeEntry();
                } catch (Exception e) {
                    System.out.println("Ошибка: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.out.println("Ошибка при записи ZIP - архива: " + e.getMessage());
        }
    }

    public static void openZip(String fromPath, String toPath) {
        try (ZipInputStream zin = new ZipInputStream(
                new FileInputStream(fromPath))) {
            ZipEntry entry;
            while ((entry = zin.getNextEntry()) != null) {
                File newFile = new File(toPath, entry.getName());
                FileOutputStream fout = new FileOutputStream(newFile);
                for (int c = zin.read(); c != -1; c = zin.read()) {
                    fout.write(c);
                }
                fout.flush();
                zin.closeEntry();
                fout.close();
            }
        } catch (Exception e) {
            System.out.println("Ошибка при распаковке архива: " + e.getMessage());
        }
    }

    public static GameProgress openProgress(String from) {
        GameProgress gameProgress = null;
        try (FileInputStream fis = new FileInputStream(from);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            gameProgress = (GameProgress) ois.readObject();
        } catch (Exception e) {
            System.out.println("Ошибка при десериализации: " + e.getMessage());
        }
        return gameProgress;
    }
}

