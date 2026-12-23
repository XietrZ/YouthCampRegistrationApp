package com.youthcamp.registration;

import com.youthcamp.registration.config.AppConstants;
import com.youthcamp.registration.config.AppPaths;
import com.youthcamp.registration.config.LoggingConfig;
import com.youthcamp.registration.model.ThemeMode;
import com.youthcamp.registration.ui.AppIcons;
import com.youthcamp.registration.ui.Dialogs;
import com.youthcamp.registration.ui.MainView;
import com.youthcamp.registration.ui.ThemeManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class YouthCampRegistrationApp extends Application {

    private static final Logger LOGGER = LoggerFactory.getLogger(YouthCampRegistrationApp.class);

    private AppContext appContext;
    private MainView mainView;

    @Override
    public void start(Stage stage) {
        try {
            AppPaths appPaths = AppPaths.systemDefault();
            appPaths.ensureDirectoriesExist();
            LoggingConfig.configure(appPaths.logDirectory());
            LOGGER.info("Starting {}", AppConstants.APPLICATION_NAME);

            appContext = new AppContext(appPaths);
            mainView = new MainView(appContext);

            Scene scene = new Scene(mainView, 1240, 780);
            ThemeMode themeMode = appContext.settingsService().load().themeMode();
            ThemeManager.apply(scene, themeMode);
            mainView.applyTheme(themeMode);

            stage.setTitle(AppConstants.DISPLAY_NAME);
            AppIcons.apply(stage);
            stage.setMinWidth(1080);
            stage.setMinHeight(700);
            stage.setScene(scene);
            stage.setOnCloseRequest(event -> shutdown());
            stage.show();
        } catch (Exception exception) {
            LOGGER.error("Unable to start YouthCampRegistrationApp", exception);
            Dialogs.error(null, "Unable to start Youth Camp Registration", exception.getMessage());
            throw exception instanceof RuntimeException runtimeException
                    ? runtimeException
                    : new IllegalStateException(exception);
        }
    }

    @Override
    public void stop() {
        shutdown();
    }

    private void shutdown() {
        if (mainView != null) {
            try {
                mainView.backupOnExitIfEnabled();
            } catch (RuntimeException exception) {
                LOGGER.warn("Automatic backup on exit failed", exception);
            }
        }
        LOGGER.info("Stopping {}", AppConstants.APPLICATION_NAME);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
