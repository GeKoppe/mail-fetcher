package org.dmsextension.paperless.mail;

import jakarta.mail.*;
import org.dmsextension.paperless.mail.cache.SystemCache;
import org.dmsextension.paperless.mail.fetch.FetchWorker;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws MessagingException {
        SystemCache.initCaches();
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
        scheduler.scheduleAtFixedRate(new FetchWorker(), 0, 10, TimeUnit.MINUTES);
    }
}