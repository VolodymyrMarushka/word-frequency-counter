package javatest.app;

import javatest.concurrent.model.TokenizationSource;
import javatest.concurrent.queue.PoisonPill;
import javatest.concurrent.queue.TokenQueue;
import javatest.concurrent.task.TokenProducerTask;
import javatest.concurrent.task.TokenConsumerTask;
import javatest.counter.WordCounter;
import javatest.report.Reporter;
import javatest.sorter.WordFrequencySorter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ConcurrentWordFrequencyApp {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConcurrentWordFrequencyApp.class);

    private final List<TokenizationSource> tokenizationSources;
    private final TokenQueue tokenQueue;
    private final WordCounter counter;
    private final WordFrequencySorter sorter;
    private final Reporter reporter;

    public ConcurrentWordFrequencyApp(List<TokenizationSource> tokenizationSources,
                                      TokenQueue tokenQueue,
                                      WordCounter counter,
                                      WordFrequencySorter sorter,
                                      Reporter reporter) {
        this.tokenizationSources = tokenizationSources;
        this.tokenQueue = tokenQueue;
        this.counter = counter;
        this.sorter = sorter;
        this.reporter = reporter;
    }

    public void run() {
        LOGGER.info("Starting concurrent word frequency analysis...");

        ExecutorService producerExecutor = Executors.newFixedThreadPool(tokenizationSources.size());
        ExecutorService consumerExecutor = Executors.newSingleThreadExecutor();
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

        ScheduledFuture<?> scheduledReport = scheduler.scheduleAtFixedRate(
                this::reportCurrentSnapshot, 10, 10, TimeUnit.SECONDS
        );

        try {
            consumerExecutor.submit(new TokenConsumerTask(tokenQueue, counter));

            List<Future<?>> producerFutures = new ArrayList<>();
            for (TokenizationSource tokenizationSource : tokenizationSources) {
                Future<?> future = producerExecutor.submit(
                        new TokenProducerTask(tokenQueue, tokenizationSource.reader(), tokenizationSource.tokenizer())
                );
                producerFutures.add(future);
            }

            awaitProducers(producerExecutor, producerFutures);

            tokenQueue.put(PoisonPill.VALUE);

            awaitConsumer(consumerExecutor);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.error("Main thread interrupted", e);
        } finally {
            scheduledReport.cancel(false);
            shutdownNow(scheduler);
            reportCurrentSnapshot();
            LOGGER.info("Concurrent word frequency analysis completed.");
        }
    }


    private void awaitProducers(ExecutorService producerExecutor, List<Future<?>> futures) throws InterruptedException {
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (ExecutionException e) {
                LOGGER.error("Producer failed", e.getCause());
            }
        }
        producerExecutor.shutdown();
    }

    private void awaitConsumer(ExecutorService consumerExecutor) throws InterruptedException {
        consumerExecutor.shutdown();
        if (!consumerExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
            LOGGER.warn("Consumer did not finish within timeout, forcing shutdown.");
            consumerExecutor.shutdownNow();
        }
    }

    private void shutdownNow(ExecutorService executor) {
        executor.shutdown();
        executor.shutdownNow();
    }

    private void reportCurrentSnapshot() {
        try {
            reporter.report(sorter.sort(counter.snapshot()));
        } catch (Exception e) {
            LOGGER.error("Error generating report", e);
        }
    }

}