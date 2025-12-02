
package com.crio.warmup.stock.quotes;

import com.crio.warmup.stock.PortfolioManagerApplication;
import com.crio.warmup.stock.dto.Candle;
import com.crio.warmup.stock.dto.TiingoCandle;
import com.crio.warmup.stock.exception.StockQuoteServiceException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.springframework.web.client.RestTemplate;

public class TiingoService implements StockQuotesService {
  private String token1 =  "fc951a4e3add28d66848b3946d8fb93d22a2f4e1";

  private RestTemplate restTemplate ;
  

  public TiingoService(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }


  // TODO: CRIO_TASK_MODULE_ADDITIONAL_REFACTOR
  //  Implement getStockQuote method below that was also declared in the interface.

  // Note:
  // 1. You can move the code from PortfolioManagerImpl#getStockQuote inside newly created method.
  // 2. Run the tests using command below and make sure it passes.
  //    ./gradlew test --tests TiingoServiceTest


  //CHECKSTYLE:OFF

  // TODO: CRIO_TASK_MODULE_ADDITIONAL_REFACTOR
  //  Write a method to create appropriate url to call the Tiingo API.


  public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
  throws JsonProcessingException , StockQuoteServiceException {
    
    List<Candle> arr = new ArrayList<>();
      
      try {
        ObjectMapper om = new ObjectMapper();
    om.registerModule(new JavaTimeModule());
     arr = new ArrayList<>();
      String apikey = buildUri(symbol, from, to);
    String quotes = restTemplate.getForObject(apikey , String.class);
      arr=Arrays.asList(om.readValue(quotes, TiingoCandle[].class));
        
      } catch ( JsonProcessingException e) {
        //TODO: handle exception
        throw new StockQuoteServiceException("error from tingo service" , e);
      }
      catch (NullPointerException e ){
        throw new StockQuoteServiceException("null values found from tiingo",e);
      }
      catch(Exception e){
        throw new RuntimeException();
      }
    


  

  
    
    arr.sort(Comparator.comparing(Candle::getDate));

     return arr;
}


  




  protected String buildUri(String symbol, LocalDate from, LocalDate to) {
    String input_curl = "https://api.tiingo.com/tiingo/daily/"+symbol+ "/prices?startDate="+from+"&endDate="+to+"&token="+PortfolioManagerApplication.getToken();
    return input_curl;
  }

}







  // TODO: CRIO_TASK_MODULE_EXCEPTIONS
  //  1. Update the method signature to match the signature change in the interface.
  //     Start throwing new StockQuoteServiceException when you get some invalid response from
  //     Tiingo, or if Tiingo returns empty results for whatever reason, or you encounter
  //     a runtime exception during Json parsing.
  //  2. Make sure that the exception propagates all the way from
  //     PortfolioManager#calculateAnnualisedReturns so that the external user's of our API
  //     are able to explicitly handle this exception upfront.

  //CHECKSTYLE:OFF



