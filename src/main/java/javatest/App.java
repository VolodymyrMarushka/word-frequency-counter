package javatest;

import javatest.app.ConcurrentWordFrequencyApp;
import javatest.app.SimpleWordFrequencyApp;
import javatest.config.ConcurrentAppConfig;
import javatest.config.SimpleAppConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class App {

    private static final Logger LOGGER = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) {

        // Task 1
        SimpleAppConfig simpleAppConfig = new SimpleAppConfig();
        var wordFrequencyApp = new SimpleWordFrequencyApp(
                simpleAppConfig.characterReader(),
                simpleAppConfig.tokenizer(),
                simpleAppConfig.wordCounter(),
                simpleAppConfig.sorter(),
                simpleAppConfig.reporter());

        LOGGER.info("Running simple word frequency application...");
        wordFrequencyApp.run();


        // Task 2
        ConcurrentAppConfig concurrentAppConfig = new ConcurrentAppConfig();
        var concurrentWordFrequencyApp = new ConcurrentWordFrequencyApp(
                concurrentAppConfig.sources(),
                concurrentAppConfig.wordQueue(),
                concurrentAppConfig.wordCounter(),
                concurrentAppConfig.sorter(),
                concurrentAppConfig.reporter()
        );

        LOGGER.info("Running concurrent word frequency application...");
        concurrentWordFrequencyApp.run();

    }

}
