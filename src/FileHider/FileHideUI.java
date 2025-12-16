package FileHider;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.io.File;
import java.nio.file.*;
import java.nio.file.attribute.DosFileAttributeView;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import db.DatabaseHelper;

public class FileHideUI extends Application {

    private Label info = new Label("Select a file to hide/unhide");
    private File selectedFile = null;
    private ListView<String> hiddenList = new ListView<>();

    @Override
    public void start(Stage primaryStage) {

        Button select = new Button("Select File to Hide");
        Button hide = new Button("Hide File");
        Button refreshList = new Button("Refresh Hidden Files");
        Button unhideSelected = new Button("Unhide Selected File");

        // Select & hide file logic
        select.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            selectedFile = chooser.showOpenDialog(primaryStage);
            if (selectedFile != null) {
                info.setText("Selected: " + selectedFile.getAbsolutePath());
            } else {
                info.setText("No file selected!");
            }
        });

        hide.setOnAction(e -> {
            if (selectedFile == null) {
                info.setText("Please select a file first!");
                return;
            }
            if (hideFile(selectedFile)) {
                info.setText("✅ File hidden & stored in DB!");
                refreshHiddenFiles();
            } else {
                info.setText("❌ Failed to hide file!");
            }
        });

        refreshList.setOnAction(e -> refreshHiddenFiles());

        unhideSelected.setOnAction(e -> {
            String selectedName = hiddenList.getSelectionModel().getSelectedItem();
            if (selectedName == null) {
                info.setText("⚠ Select a hidden file from the list!");
                return;
            }

            DirectoryChooser chooser = new DirectoryChooser();
            chooser.setTitle("Select folder to unhide file");
            File targetFolder = chooser.showDialog(primaryStage);
            if (targetFolder == null) {
                info.setText("Select folder to unhide!");
                return;
            }

            if (unhideFileByName(selectedName, targetFolder)) {
                info.setText("✅ File unhidden & DB updated!");
                refreshHiddenFiles();
            } else {
                info.setText("❌ Failed to unhide file!");
            }
        });

        // Layout
        VBox layout = new VBox(10, select, hide, refreshList, hiddenList, unhideSelected, info);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
        Scene scene = new Scene(layout, 500, 400);
        primaryStage.setTitle("File Hider App");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Initial load of hidden files
        refreshHiddenFiles();
    }

    // Return hidden folder path
    public static File getHiddenFolder() throws Exception {
        String hiddenFolderPath = System.getProperty("user.home") + "\\AppData\\Local\\FileHiderStorage";
        File folder = new File(hiddenFolderPath);
        if (!folder.exists()) folder.mkdirs();

        Path path = folder.toPath();
        DosFileAttributeView view = Files.getFileAttributeView(path, DosFileAttributeView.class);
        if (view != null) view.setHidden(true); // system + hidden
        return folder;
    }

    // Hide file: move to hidden folder + DB insert
    private static boolean hideFile(File file) {
        try {
            File hiddenFolder = getHiddenFolder();
            String newFileName = System.currentTimeMillis() + "_" + file.getName();
            File dest = new File(hiddenFolder, newFileName);

            Files.move(file.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);

            DosFileAttributeView view = Files.getFileAttributeView(dest.toPath(), DosFileAttributeView.class);
            if (view != null) view.setHidden(true);

            // Insert into DB
            try (Connection conn = DatabaseHelper.connect()) {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO hidden_files (file_name, file_path, is_hidden) VALUES (?, ?, 1)"
                );
                ps.setString(1, file.getName());
                ps.setString(2, dest.getAbsolutePath());
                ps.executeUpdate();
            }

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Refresh hidden files list from DB
    private void refreshHiddenFiles() {
        hiddenList.getItems().clear();
        try (Connection conn = DatabaseHelper.connect();
             PreparedStatement ps = conn.prepareStatement("SELECT file_name FROM hidden_files WHERE is_hidden=1");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hiddenList.getItems().add(rs.getString("file_name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Unhide file by name (selected from ListView)
    private boolean unhideFileByName(String originalName, File targetFolder) {
        try (Connection conn = DatabaseHelper.connect();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT file_path FROM hidden_files WHERE file_name=? AND is_hidden=1")) {
            ps.setString(1, originalName);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return false;

            File hiddenFile = new File(rs.getString(1));
            if (!hiddenFile.exists()) return false;

            File dest = new File(targetFolder, originalName);
            Files.move(hiddenFile.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);

            DosFileAttributeView view = Files.getFileAttributeView(dest.toPath(), DosFileAttributeView.class);
            if (view != null) view.setHidden(false);

            try (PreparedStatement ps2 = conn.prepareStatement(
                    "UPDATE hidden_files SET is_hidden=0, file_path=? WHERE file_name=?")) {
                ps2.setString(1, dest.getAbsolutePath());
                ps2.setString(2, originalName);
                ps2.executeUpdate();
            }

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Safe method to open this UI from other classes
    public static void showStage() {
        Platform.runLater(() -> {
            try {
                FileHideUI ui = new FileHideUI();
                Stage stage = new Stage();
                ui.start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    public static void main(String[] args) {
        Application.launch(args);
    }
}