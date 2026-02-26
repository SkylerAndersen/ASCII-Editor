import java.util.ArrayList;
import java.util.LinkedList;

public class SimpleScheduler {
    private final Thread alternateExecutionRunner = new Thread(this::alternateThreadTask);
    private final LinkedList<Pair> tasks = new LinkedList<>();
    private final Object notifier = new Object();
    private boolean threadStarted;
    public SimpleScheduler () {
        threadStarted = false;
        alternateExecutionRunner.start();
        synchronized (notifier) {
            while (!threadStarted) {
                try {
                    notifier.wait();
                } catch (Exception e) {
                    System.err.println(e.getMessage());
                    System.err.println("Failed to wait for notifier.");
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }
    public void runInXMillis (int delay, Runnable task) {
        synchronized (notifier) {
//            System.out.println("Queued task for: " + delay);
            tasks.addLast(new Pair(System.currentTimeMillis()+delay,task));
            notifier.notifyAll();
        }
    }

    public boolean ok () {
        return threadStarted;
    }

    private void alternateThreadTask () {
        synchronized (notifier) {
            threadStarted = true;
            notifier.notifyAll();
        }
        while (true) {
            ArrayList<Runnable> tasksToRun = new ArrayList<>();
            synchronized (notifier) {
                while (tasks.size() == 0) {
                    try {
                        notifier.wait();
                    } catch (Exception e) {
                        System.err.println(e.getMessage());
                        System.err.println("Failed to wait for notifier.");
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                while (true) {
                    long currentTime = System.currentTimeMillis();
                    long minTimeForExecution = tasks.get(0).timeForExecution;
                    for (int i = tasks.size()-1; i >= 0; i--) {
                        if (tasks.get(i).timeForExecution <= currentTime)
                            tasksToRun.add(tasks.get(i).task);

                        if (tasks.get(i).timeForExecution < minTimeForExecution)
                            minTimeForExecution = tasks.get(i).timeForExecution;

                        if (tasks.get(i).timeForExecution <= currentTime)
                            tasks.remove(i);
                    }

                    if (tasksToRun.size() > 0)
                        break;

                    try {
                        notifier.wait(minTimeForExecution-currentTime);
                    } catch (Exception e) {
                        System.err.println(e.getMessage());
                        System.err.println("Failed to wait for notifier.");
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
            for (Runnable task : tasksToRun)
                task.run();
        }
    }
    private record Pair (long timeForExecution, Runnable task) {}
}
