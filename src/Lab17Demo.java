public class Lab17Demo {
    public static void main(String[] args) {
        runIteratorDemo();
        System.out.println();
        runObserverDemo();
    }

    private static void runIteratorDemo() {
        int N = 63;
        int seed = 2022;

        AVLTree<Integer> t = AVLTree.buildFixedAVL(N, seed);

        System.out.println("=== PREORDER (required) ===");
        for (Iterator<Integer> itr = t.iterator(); itr.hasNext(); ) {
            System.out.print(itr.next() + " ");
        }
        System.out.println("\n");

        System.out.println("=== POSTORDER (challenge) ===");
        for (Iterator<Integer> itr = t.postorderIterator(); itr.hasNext(); ) {
            System.out.print(itr.next() + " ");
        }
        System.out.println();

        // expected preorder:
        // 32 19 9 5 2 1 0 3 4 7 6 8 16 13 11 10 12 15 14 17 18 27 23 21 20 22 25 24 26 30 29 28 31
        // 47 40 36 34 33 35 38 37 39 44 42 41 43 45 46 55 50 48 49 52 51 54 53 59 57 56 58 61 60 62
        //
        // expected postorder (challenge):
        // 0 1 4 3 2 6 8 7 5 10 12 11 14 15 13 18 17 16 9 20 22 21 24 26 25 23 28 29 31 30 27 19 33
        // 35 34 37 39 38 36 41 43 42 46 45 44 40 49 48 51 53 54 52 50 56 58 57 60 62 61 59 55 47 32
    }

    private static void runObserverDemo() {
        System.out.println("=== OBSERVER (Twitter) ===");
        TwitterAccount acc = new TwitterAccount("cmu_robotics");

        Observer<String> retweeter = (tweet) ->
                System.out.println("[RT BOT] " + tweet + " 🔁");

        Observer<String> analyst = (tweet) -> {
            int len = tweet.length();
            System.out.println("[ANALYST] len=" + len + " | " + tweet);
        };

        Observer<String> memer = (tweet) ->
                System.out.println("[MEME] me when I see: " + tweet + " 😂");

        acc.subscribe(retweeter);
        acc.subscribe(analyst);
        acc.subscribe(memer);

        // >= 3 tweets
        acc.publishTweet("Observer pattern ready.");
        acc.publishTweet("AVLTree preorder iterator works.");
        acc.publishTweet("Challenge: postorder iterator also works!");
    }
}
