
package com.crio.warmup.stock.portfolio;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.time.temporal.ChronoUnit.SECONDS;
import com.crio.warmup.stock.PortfolioManagerApplication;
import com.crio.warmup.stock.dto.AnnualizedReturn;
import com.crio.warmup.stock.dto.Candle;
import com.crio.warmup.stock.dto.PortfolioTrade;
import com.crio.warmup.stock.dto.TiingoCandle;
import com.crio.warmup.stock.exception.StockQuoteServiceException;
import com.crio.warmup.stock.quotes.StockQuotesService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.springframework.web.client.RestTemplate;

public class PortfolioManagerImpl implements PortfolioManager {


//this is the error

  private RestTemplate restTemplate;
 private StockQuotesService service ;
  // Caution: Do not delete or modify the constructor, or else your build will break!
  // This is absolutely necessary for backward compatibility
  protected PortfolioManagerImpl(StockQuotesService service) {
    this.service=service;
    

  }

  protected PortfolioManagerImpl(RestTemplate restTemplate){
    this.restTemplate=restTemplate;
  }
  


  //TODO: CRIO_TASK_MODULE_REFACTOR
  // 1. Now we want to convert our code into a module, so we will not call it from main anymore.
  //    Copy your code from Module#3 PortfolioManagerApplication#calculateAnnualizedReturn
  //    into #calculateAnnualizedReturn function here and ensure it follows the method signature.
  // 2. Logic to read Json file and convert them into Objects will not be required further as our
  //    clients will take care of it, going forward.

  // Note:
  // Make sure to exercise the tests inside PortfolioManagerTest using command below:
  // ./gradlew test --tests PortfolioManagerTest

  //CHECKSTYLE:OFF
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

  static Double getOpeningPriceOnStartDate(List<Candle> candles) {
    

    return candles.get(0).getOpen() ;
 }


 public static Double getClosingPriceOnEndDate(List<Candle> candles) {
    return candles.get(candles.size()-1).getClose();
 }

 public  List<AnnualizedReturn> calculateAnnualizedReturn(List<PortfolioTrade> portfolioTrades,
  LocalDate endDate) {
    List<AnnualizedReturn> ann = new ArrayList<>();
    for(PortfolioTrade trade : portfolioTrades){
      List<Candle> candles = new ArrayList<>();
      try {
        candles = service.getStockQuote(trade.getSymbol(), trade.getPurchaseDate(), endDate);
      } catch (JsonProcessingException e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      } catch (StockQuoteServiceException e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }
      AnnualizedReturn arr = calculateAnnualizedReturns(endDate, trade, getOpeningPriceOnStartDate(candles), getClosingPriceOnEndDate(candles));
     ann.add(arr);

    }
    ann.sort(getComparator());
 return ann;

  }



  private Comparator<AnnualizedReturn> getComparator() {
    return Comparator.comparing(AnnualizedReturn::getAnnualizedReturn).reversed();
  }

  //CHECKSTYLE:OFF

  // TODO: CRIO_TASK_MODULE_REFACTOR
  //  Extract the logic to call Tiingo third-party APIs to a separate function.
  //  Remember to fill out the buildUri function and use that.



  public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
      throws JsonProcessingException {
        List<Candle> arr = new ArrayList<>();
    
   
      String url = buildUri(symbol, from, to);
    Candle[] quotes = restTemplate.getForObject(url,TiingoCandle[].class);
    for(Candle quote : quotes){
      arr.add(quote);
    }
     return arr;
  }

  protected String buildUri(String symbol, LocalDate startDate, LocalDate endDate) {
    String input_curl = "https://api.tiingo.com/tiingo/daily/"+symbol+ "/prices?startDate=" +startDate +"&endDate="+endDate +"&token="+PortfolioManagerApplication.getToken();
    return input_curl;
  }


  // ¶TODO: CRIO_TASK_MODULE_ADDITIONAL_REFACTOR
  //  Modify the function #getStockQuote and start delegating to calls to
  //  stockQuoteService provided via newly added constructor of the class.
  //  You also have a liberty to completely get rid of that function itself, however, make sure
  //  that you do not delete the #getStockQuote function.

}
