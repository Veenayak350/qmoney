
package com.crio.warmup.stock;


import com.crio.warmup.stock.dto.*;
import com.crio.warmup.stock.log.UncaughtExceptionHandler;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.exc.StreamReadException;
import com.fasterxml.jackson.databind.DatabindException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.crio.warmup.stock.portfolio.PortfolioManager;
import com.crio.warmup.stock.portfolio.PortfolioManagerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.core.task.support.TaskExecutorAdapter;
import org.springframework.http.HttpEntity;
import org.springframework.web.client.RestTemplate;


public class PortfolioManagerApplication {
 

  // TODO: CRIO_TASK_MODULE_JSON_PARSING
  //  Task:
  //       - Read the json file provided in the argument[0], The file is available in the classpath.
  //       - Go through all of the trades in the given file,
  //       - Prepare the list of all symbols a portfolio has.azl,asdfghjk
  //       - if "trades.json" has trades like
  //dsfghjk
  //         [{ "symbol": "MSFT"}, { "symbol": "AAPL"}, { "symbol": "GOOGL"}]
  //         Then you should return ["MSFT", "AAPL", "GOOGL"]
  //  Hints:
  //    1. Go through two functions provided - #resolveFileFromResources() and #getObjectMapper
  //       Check if they are of any help to you.
  //    2. Return the list of all symbols in the same order as provided in json.

 













  public static String getToken(){
     String token =  "fc951a4e3add28d66848b3946d8fb93d22a2f4e1";
    return token;
  }






  //  Note:
  //  1. There can be few unused imports, you will need to fix them to make the build pass.
  //  2. You can use "./gradlew build" to check if your code builds successfully.gtvhbj
//refactored code 
  public static List<String> mainReadFile(String[] args) throws IOException, URISyntaxException {

  List<PortfolioTrade> trades = readTradesFromJson(args[0]);
   List<String> output = new ArrayList<>();
   for(PortfolioTrade trade: trades){
    output.add(trade.getSymbol());
   }
   return output;
   
  }






  // TODO: CRIO_TASK_MODULE_REST_API
  //  Find out the closing price of each stock on the end_date and return the list
  //  of all symbols in ascending order by its close value on end date.

  // Note:
  // 1. You may have to register on Tiingo to get the api_token.
  // 2. Look at args parameter and the module instructions carefully.
  // 2. You can copy relevant code from #mainReadFile to parse the Json.
  // 3. Use RestTemplate#getForObject in order to call the API,
  //    and deserialize the results in List<Candle>



  private static void printJsonObject(Object object) throws IOException {
    Logger logger = Logger.getLogger(PortfolioManagerApplication.class.getCanonicalName());
    ObjectMapper mapper = new ObjectMapper();
    logger.info(mapper.writeValueAsString(object));
  }

  private static File resolveFileFromResources(String filename) throws URISyntaxException {
    return Paths.get(
        Thread.currentThread().getContextClassLoader().getResource(filename).toURI()).toFile();
  }

  private static ObjectMapper getObjectMapper() {
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    return objectMapper;
  }


  // TODO: CRIO_TASK_MODULE_JSON_PARSING
  //  Follow the instructions provided in the task documentation and fill up the correct values for
  //  the variables provided. First value is provided for your reference.
  //  A. Put a breakpoint on the first line inside mainReadFile() which says
  //    return Collections.emptyList();
  //  B. Then Debug the test #mainReadFile provided in PortfoliomanagerApplicationTest.java
  //  following the instructions to run the test.
  //  Once you are able to run the test, perform following tasks and record the output as a
  //  String in the function below.
  //  Use this link to see how to evaluate expressions -
  //  https://code.visualstudio.com/docs/editor/debugging#_data-inspection
  //  1. evaluate the value of "args[0]" and set the value
  //     to the variable named valueOfArgument0 (This is implemented for your reference.)
  //  2. In the same window, evaluate the value of expression below and set it
  //  to resultOfResolveFilePathArgs0
  //     expression ==> resolveFileFromResources(args[0])
  //  3. In the same window, evaluate the value of expression below and set it
  //  to toStringOfObjectMapper.
  //  You might see some garbage numbers in the output. Dont worry, its expected.
  //    expression ==> getObjectMapper().toString()
  //  4. Now Go to the debug window and open stack trace. Put the name of the function you see at
  //  second place from top to variable functionNameFromTestFileInStackTrace
  //  5. In the same window, you will see the line number of the function in the stack trace window.
  //  assign the same to lineNumberFromTestFileInStackTrace
  //  Once you are done with above, just run the corresponding test and
  //  make sure its working as expected. use below command to do the same.
  //  ./gradlew test --tests PortfolioManagerApplicationTest.testDebugValues

  public static List<String> debugOutputs() {

     String valueOfArgument0 = "trades.json";
     String resultOfResolveFilePathArgs0 = "trades.json";
     String toStringOfObjectMapper = "ObjectMapper";
     String functionNameFromTestFileInStackTrace = "mainReadFile";
     String lineNumberFromTestFileInStackTrace = "";


    return Arrays.asList(new String[]{valueOfArgument0, resultOfResolveFilePathArgs0,
        toStringOfObjectMapper, functionNameFromTestFileInStackTrace,
        lineNumberFromTestFileInStackTrace});
  }


  // Note:
  // Remember to confirm that you are getting same results for annualized returns as in Module 3.
  public static List<String> mainReadQuotes(String[] args) throws IOException, URISyntaxException {
    String file = args[0];
    File content = resolveFileFromResources(file);
    ObjectMapper objectmapper = getObjectMapper();
    PortfolioTrade[] trades = objectmapper.readValue(content,PortfolioTrade[].class);
    RestTemplate resttemp = new RestTemplate();
    
    List<TotalReturnsDto> stockList = new ArrayList<>();
  
    for(PortfolioTrade trade : trades){
      String url = prepareUrl (trade, LocalDate.parse(args[1]), getToken() );
    TiingoCandle[] quotes = resttemp.getForObject(url,TiingoCandle[].class);

    stockList.add( new TotalReturnsDto(trade.getSymbol(), quotes[quotes.length -1].getClose()));
    }
    
  stockList.sort( new sortbasedonclosing());
    List<String> arr = new ArrayList<>();
    for(TotalReturnsDto re : stockList){
      arr.add(re.getSymbol());
    }

     return arr;
  }

  // TODO:
  //  After refactor, make sure that the tests pass by using these two commands
  //  ./gradlew test --tests PortfolioManagerApplicationTest.readTradesFromJson
  //  ./gradlew test --tests PortfolioManagerApplicationTest.mainReadFile
  
// this the method to fetch form tiingo

  // TODO:
  //  Build the Url using given parameters and use this function in your code to cann the API.
  public static String prepareUrl(PortfolioTrade trade, LocalDate endDate, String token){
    String input_curl = "https://api.tiingo.com/tiingo/daily/"+trade.getSymbol()+ "/prices?startDate=" +trade.getPurchaseDate() +"&endDate="+endDate +"&token="+token;
     return input_curl;
  }
// this the json testcase 
    public static List<PortfolioTrade> readTradesFromJson (String file) throws URISyntaxException, StreamReadException, DatabindException, IOException{
  File content = resolveFileFromResources(file);
  ObjectMapper objectmapper = getObjectMapper();
  PortfolioTrade[] trades = objectmapper.readValue(content,PortfolioTrade[].class);
  List<PortfolioTrade> port = new ArrayList<>();

  for(PortfolioTrade trade : trades){
    port.add(trade);
  }
  return port;

}
  // TODO:
  //  Ensure all tests are passing using below command
  //  ./gradlew test --tests ModuleThreeRefactorTest
  static Double getOpeningPriceOnStartDate(List<Candle> candles) {
    

     return candles.get(0).getOpen() ;
  }


  public static Double getClosingPriceOnEndDate(List<Candle> candles) {
     return candles.get(candles.size()-1).getClose();
  }


  public static List<Candle> fetchCandles(PortfolioTrade trade, LocalDate endDate, String token){
    List<Candle> arr = new ArrayList<>();
    
    RestTemplate resttemp = new RestTemplate();
  
    
      String url = prepareUrl(trade, endDate, token );
    Candle[] quotes = resttemp.getForObject(url,TiingoCandle[].class);
    for(Candle quote : quotes){
      arr.add(quote);
    }

    

     return arr;
  }

  public static List<AnnualizedReturn> mainCalculateSingleReturn(String[] args)
      throws IOException, URISyntaxException {
        List<PortfolioTrade> trades = readTradesFromJson(args[0]);
        List<AnnualizedReturn> ann = new ArrayList<>();
        for(PortfolioTrade trade : trades){
          List<Candle> candles = fetchCandles(trade, LocalDate.parse(args[1]), PortfolioManagerApplication.getToken());
          AnnualizedReturn arr = calculateAnnualizedReturns(LocalDate.parse(args[1]), trade, getOpeningPriceOnStartDate(candles), getClosingPriceOnEndDate(candles));
         ann.add(arr);

        }
        Collections.sort(ann,new annreturncomp());
     return ann;
  }

  // TODO: CRIO_TASK_MODULE_CALCULATIONS
  //  Return the populated list of AnnualizedReturn for all stocks.
  //  Annualized returns should be calculated in two steps:
  //   1. Calculate totalReturn = (sell_value - buy_value) / buy_value.
  //      1.1 Store the same as totalReturns
  //   2. Calculate extrapolated annualized returns by scaling the same in years span.
  //      The formula is:
  //      annualized_returns = (1 + total_returns) ^ (1 / total_num_years) - 1
  //      2.1 Store the same as annualized_returns
  //  Test the same using below specified command. The build should be successful.
  //     ./gradlew test --tests PortfolioManagerApplicationTest.testCalculateAnnualizedReturn

  public static AnnualizedReturn calculateAnnualizedReturns(LocalDate endDate,
      PortfolioTrade trade, Double buyPrice, Double sellPrice) {
        Double buy_value = buyPrice*trade.getQuantity();
        Double sell_value = sellPrice*trade.getQuantity();
        Double total_returns = (sell_value-buy_value)/buy_value;
        long total_days= ChronoUnit.DAYS.between(trade.getPurchaseDate(), endDate);
        Double total_num_years = total_days/365D;
        Double annulized_returns = Math.pow(1+total_returns,(1/total_num_years))-1;
        
      return new AnnualizedReturn(trade.getSymbol(), annulized_returns, total_returns);
  }
//   public static List<AnnualizedReturn> mainCalculateReturnsAfterRefactor(String[] args)
//   throws Exception {
//    String file = args[0];
//    LocalDate endDate = LocalDate.parse(args[1]);
//   List<PortfolioTrade> par = readTradesFromJson(file);
//   RestTemplate res = new RestTemplate();
//    PortfolioManager portfolioManager =  PortfolioManagerFactory.getPortfolioManager(res) ;
//   return portfolioManager.calculateAnnualizedReturn(par, endDate);
// }

public static void main(String[] args) throws Exception {
    Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionHandler());
    ThreadContext.put("runId", UUID.randomUUID().toString());

    


  }
  
}
class sortbasedonclosing implements Comparator<TotalReturnsDto>{

  @Override
  public int compare(TotalReturnsDto arg0, TotalReturnsDto arg1) {
    if(arg0.getClosingPrice()>arg1.getClosingPrice())
    return 1;
    else if (arg0.getClosingPrice()<arg1.getClosingPrice())
    return -1;
    else 
    return 0;
  }
}
  



//change already done  
  



//changed jhvhbbnbncfgbmbvcbvxbncn 




  // TODO: CRIO_TASK_MODULE_REFACTOR
  //  Once you are done with the implementation inside PortfolioManagerImpl and
  //  PortfolioManagerFactory, create PortfolioManager using PortfolioManagerFactory.
  //  Refer to the code from previous modules to get the List<PortfolioTrades> and endDate, and
  //  call the newly implemented method in PortfolioManager to calculate the annualized returns.

  // Note:
  // Remember to confirm that you are getting same results for annualized returns as in Module 3.

  



