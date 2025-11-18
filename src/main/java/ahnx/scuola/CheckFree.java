package ahnx.scuola;

import java.util.Map;

public class CheckFree implements Runnable {

    private volatile Map<String, Integer> free;

    @Override
    public void run() {
        throw new UnsupportedOperationException("Unimplemented method 'run'");
    }

}
