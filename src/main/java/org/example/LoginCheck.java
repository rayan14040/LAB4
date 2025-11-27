package org.example;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;


public class LoginCheck {

    // limits from Main (n and t)
    private final int MaxAtmpt;   // how many fails allowed
    private final int BlockTime;  // block time (seconds)

    // store failed attempts for each user
    private final Map<String, Integer> attempts = new HashMap<>();

    // store users that are currently blocked + until when
    private final Map<String, Long> blockedUntil = new HashMap<>();

    public LoginCheck(int MaxAtmpt, int BlockTime) {
        this.MaxAtmpt = MaxAtmpt;
        this.BlockTime = BlockTime;

        // start cleaner thread (checks expired blocks every second)
        CleanRegister();
    }

    //Thread #1
    public void FailedAtmpt(String username) {
        Thread t = new Thread(() -> registerFailedAttempt(username));
        t.setDaemon(true);
        t.start();
    }


    //Increase counter for this user.
    //if user reached the limit -> block him for BlockTime seconds.

    private synchronized void registerFailedAttempt(String username) {
        int current = attempts.getOrDefault(username, 0);
        current++;
        attempts.put(username, current);

        // reached max fails -> block user
        if (current >= MaxAtmpt) {
            long now = System.currentTimeMillis();
            blockedUntil.put(username, now + BlockTime * 1000L);

            // reset for next time he tries after block ends
            attempts.put(username, 0);

            System.out.println("User " + username +
                    " is blocked for " + BlockTime + " seconds.");
        }
    }


    //Check if user is blocked right now.
    //If block time passed -> unblock and return false.
    public synchronized boolean isBlocked(String username) {
        Long until = blockedUntil.get(username);
        if (until == null) return false;

        long now = System.currentTimeMillis();
        if (now >= until) { // time is over -> remove blocking
            blockedUntil.remove(username);
            return false;
        }
        return true;
    }


    //Return how many seconds still blocked.
    //If block is finished -> return 0.
    public synchronized long GetTime(String username) {
        Long until = blockedUntil.get(username);
        if (until == null) return 0;

        long diff = until - System.currentTimeMillis();
        if (diff <= 0) {
            blockedUntil.remove(username);
            return 0;
        }
        return diff / 1000L;
    }


    //Called when login success:
    //reset any history for this user
    public synchronized void resetUser(String username) {
        attempts.remove(username);
        blockedUntil.remove(username);
    }

    //Thread 2:checks expired blocks and cleans them
    private void CleanRegister() {
        Thread cleaner = new Thread(() -> {
            while (true) {
                long now = System.currentTimeMillis();

                synchronized (LoginCheck.this) {
                    Iterator<Map.Entry<String, Long>> it = blockedUntil.entrySet().iterator();
                    while (it.hasNext()) {
                        if (it.next().getValue() <= now) {
                            it.remove(); // unblock user
                        }
                    }
                }

                try { Thread.sleep(1000); }
                catch (InterruptedException ignored) {}
            }
        });

        cleaner.setDaemon(true);
        cleaner.start();
    }
}
