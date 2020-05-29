package com.ivacy.common;

import android.os.Handler;

/**
 * Created by munib on 12/26/17.
 */

public class StopWatch {

    public  static   StopWatch stopWatch;
    public interface StopWatchListener {
        public void onTick(String time);
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    private long startTime = 0;
    private boolean running = false;
    private long currentTime = 0;
    static Handler handler;

    public static synchronized StopWatch getStopWatch(){
        if(stopWatch==null){
            stopWatch = new StopWatch();
            handler = new Handler();
        }
        return stopWatch;
    }
    private StopWatch(){

    }
//    public StopWatch(StopWatchListener listener) {
//        this.listener = listener;
//    }

    public void start() {
        try {
            this.startTime = System.currentTimeMillis();
            this.running = true;
            handler.post(new Runnable() {
                @Override
                public void run() {
                    //lock to access running
                    synchronized (StopWatch.this) {
                        if (running) {
                            if (listener != null)
                                listener.onTick(StopWatch.this.toString());
                            handler.postDelayed(this, 1000);
                        }
                    }
                }
            });
        }catch (Exception e){

        }

    }

    /**
     * Overload
     * <p/>
     * Starts the stopwatch from an offset
     *
     * @param offset The offset in milli seconds
     */
    public void start(long offset) {
        try {
            stop();
            this.startTime = System.currentTimeMillis() - offset;
            this.running = true;
            handler.post(new Runnable() {
                @Override
                public void run() {
                    //lock to access running
                    synchronized (StopWatch.this) {
                        if (running) {
                            if (listener != null)
                                listener.onTick(StopWatch.this.toString());
                            handler.postDelayed(this, 1000);
                        }
                    }
                }
            });
        }catch (Exception e){

        }
    }

    public synchronized void stop() {
        this.running = false;
    }

    public void restart() {
        this.stop();
        this.start();
    }

    public synchronized void pause() {
        if(!isRunning()) return;
        this.running = false;
        currentTime = System.currentTimeMillis() - startTime;
    }

    public void resume() {
        if (running) return;
        synchronized (StopWatch.this) {
            this.running = true;
            this.startTime = System.currentTimeMillis() - currentTime;
        }
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (running) {
                    if(listener != null)
                        listener.onTick(StopWatch.this.toString());
                    handler.postDelayed(this, 1000);
                }
            }
        });
    }

    //elaspsed time in milliseconds
    public long getElapsedTimeMili() {
        long elapsed = 0;
        if (running) {
            elapsed = ((System.currentTimeMillis() - startTime) / 100) % 1000;
        }
        return elapsed;
    }

    //elaspsed time in seconds
    public long getElapsedTimeSecs() {
        long elapsed = 0;
        if (running) {
            elapsed = ((System.currentTimeMillis() - startTime) / 1000) % 60;
        }
        return elapsed;
    }

    //elaspsed time in minutes
    public long getElapsedTimeMin() {
        long elapsed = 0;
        if (running) {
            elapsed = (((System.currentTimeMillis() - startTime) / 1000) / 60) % 60;
        }
        return elapsed;
    }

    //elaspsed time in hours
    public long getElapsedTimeHour() {
        long elapsed = 0;
        if (running) {
            elapsed = ((((System.currentTimeMillis() - startTime) / 1000) / 60) / 60);
        }
        return elapsed;
    }

    public String toString() {
        return padZero(getElapsedTimeHour()) + ":" + padZero(getElapsedTimeMin()) + ":"
                + padZero(getElapsedTimeSecs());
    }

    public long getTotalTimeElapsed() {
        return (getElapsedTimeHour() * 60 * 60 + getElapsedTimeMin() * 60 + getElapsedTimeSecs()) * 1000;
    }

    public boolean isRunning() {
        return running;
    }

    public void setListener(StopWatchListener listener){
        this.listener = listener;
    }

    private String padZero(long time) {
        if (time < 10)
            return "0" + time;
        return String.valueOf(time);
    }

    private StopWatchListener listener = null;

    public void removeListener(){
        if(handler!=null && listener!=null) {
            handler.removeCallbacksAndMessages(null);
        }
    }

}