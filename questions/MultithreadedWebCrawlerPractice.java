public class MultithreadedWebCrawlerPractice {
    private final HtmlParser htmlParser;
    private final String hostName;
    private final ConcurrentHashMap<String, Boolean> map = new ConcurrentHashMap<>();
    private AtomicInteger numberOfUrlsToParse = new AtomicInteger(0);
    private ExecutorService executor = Executors.newFixedThreadPool(5);

    class Task implements Runnable {
        private String url;

        Task(String url) {
            this.url = url;
        }

        public void run() {
            for (String extractedUrl: htmlParser.getUrls(url)) {
                String curHostName = extractedUrl.split("/")[2];

                if (hostName.equals(curHostName) && map.putIfAbsent(extractedUrl, true) == null) {
                    numberOfUrlsToParse.addAndGet(1);
                    executor.submit(new Task(extractedUrl));
                }
            }

            numberOfUrlsToParse.addAndGet(-1);
        }

    }
    public List crawl(String startUrl, HtmlParser htmlParser) {
        this.htmlParser = htmlParser;
        hostName = startUrl.split("/")[2];

        map.put(startUrl, true);
        numberOfUrlsToParse.addAndGet(1);

        while (numberOfUrlsToParse.get() > 0) {
            
        }
    }
}