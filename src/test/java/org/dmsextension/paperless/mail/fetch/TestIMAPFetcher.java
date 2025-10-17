package org.dmsextension.paperless.mail.fetch;

import jakarta.mail.Message;
import org.dmsextension.paperless.mail.cache.SystemCache;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.fail;

public class TestIMAPFetcher {

    /**
    @Test
    public void testMessageRetrieval() {
        Message[] msg;
        try (IMAPFetcher fetcher = new IMAPFetcher.Builder()
                .user("gerritk835@gmail.com")
                .password("eocchrfpealqlxhs")
                .build()) {

            fetcher.connect();
            msg = fetcher.fetch();
        } catch (Exception ex) {
            fail();
            return;
        }

        Assertions.assertNotEquals(msg.length, 0);
    }

    @Test
    public void testMove() {
        Message[] msg;
        try (IMAPFetcher fetcher = new IMAPFetcher.Builder()
                .user(SystemCache.getEnvironmentCacheValue("IMAP_EMAIL"))
                .password(SystemCache.getEnvironmentCacheValue("IMAP_PASSWORD"))
                .build()) {

            fetcher.connect();
            msg = fetcher.fetch();
        } catch (Exception ex) {
            fail();
            return;
        }

        Assertions.assertNotEquals(msg.length, 0);
        try (IMAPFetcher fetcher = new IMAPFetcher.Builder()
                .user(SystemCache.getEnvironmentCacheValue("IMAP_EMAIL"))
                .password(SystemCache.getEnvironmentCacheValue("IMAP_PASSWORD"))
                .build()) {

            fetcher.connect();
            fetcher.moveToDone(msg);
            msg = fetcher.fetch();
        } catch (Exception ex) {
            fail();
            return;
        }

        Assertions.assertEquals(msg.length, 0);
    }
    */
}
