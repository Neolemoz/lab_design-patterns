import java.util.LinkedHashSet;
import java.util.Set;

// package-private interfaces (รวมไฟล์เดียวเพื่อความเป็นระเบียบ)
interface Observer<E> {
    void notify(E event);
}
interface Observable<E> {
    void subscribe(Observer<E> observer);
}

public class TwitterAccount implements Observable<String> {
    private final String handle;
    private final Set<Observer<String>> subscribers = new LinkedHashSet<>();

    public TwitterAccount(String handle) {
        this.handle = handle;
    }

    @Override
    public void subscribe(Observer<String> observer) {
        subscribers.add(observer);
    }

    public void publishTweet(String tweet) {
        String event = "@" + handle + ": " + tweet;
        for (Observer<String> sub : subscribers) {
            sub.notify(event);
        }
    }
}
