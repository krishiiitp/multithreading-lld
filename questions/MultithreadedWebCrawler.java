class MultithreadedWebCrawler {
    private String hostName;
    private ConcurrentHashMap <String, Boolean> urlHashMap = new ConcurrentHashMap<>();
    private ExecutorService executor = Executors.newFixedThreadPool(5);
    private AtomicInteger numberOfUrlsToParse = new AtomicInteger(0);
    private HtmlParser htmlParser;

    class Task implements Runnable {
        private String url;

        Task(String url) {
            this.url = url;
        }

        public void run() {
            for(String extractedUrl: htmlParser.getUrls(url)) {
                String curHostName = extractedUrl.split("/")[2];
                if (curHostName.equals(hostName) && urlHashMap.putIfAbsent(extractedUrl, true) == null) {
                    numberOfUrlsToParse.addAndGet(1);
                    executor.submit(new Task(extractedUrl));
                }
            }
            numberOfUrlsToParse.addAndGet(-1);
        }

        public List crawl(String startUrl, HtmlParser htmlParser) {
            hostName = startUrl.split("/")[2];
            this.htmlParser = htmlParser;

            urlHashMap.put(startUrl, true);

            numberOfUrlsToParse.addAndGet(1);
            executor.submit(new Task(startUrl));

            while (numberOfUrlsToParse.get() > 0) {
                try {
                    Thread.sleep(80);
                } catch (Exception e) {
                    // Handle Exception
                }
            }

            executor.shutdown();

            return new ArrayList<>(urlHashMap.keySet());
        }
    }
}