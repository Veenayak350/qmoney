
package com.crio.warmup.stock.quotes;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.time.temporal.ChronoUnit.SECONDS;

import com.crio.warmup.stock.dto.AlphavantageDailyResponse;
import com.crio.warmup.stock.dto.Candle;
import com.crio.warmup.stock.dto.AlphavantageCandle;
import com.crio.warmup.stock.exception.StockQuoteServiceException;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.client.RestTemplate;

public class AlphavantageService implements StockQuotesService {

private RestTemplate restTemplate;
private String api = "XDVNBNPJWSYS2XZE";

  protected  AlphavantageService(RestTemplate restTemplate){
    this.restTemplate=restTemplate;
   }


   protected String buildUri(String symbol) {
    String input_curl = "https://www.alphavantage.co/query?function=TIME_SERIES_DAILY&symbol="+symbol+"&apikey="+api;
    return input_curl;
  }
  @Override
  public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
      throws JsonProcessingException , StockQuoteServiceException {
    // TODO Auto-generated method stub
    String url = buildUri(symbol);
    

    String responsetemp;
    try {
        // ✅ Fetch API response
        responsetemp = restTemplate.getForObject(url, String.class);

        // ✅ Check for invalid API key or rate-limit errors
        if (responsetemp == null || responsetemp.contains("\"Information\"") || responsetemp.contains("Error") || responsetemp.contains("Note")) {
            throw new StockQuoteServiceException("Alpha Vantage API error: " + responsetemp);
        }

        // ✅ Parse JSON response
        AlphavantageDailyResponse response = getObjectMapper().readValue(responsetemp, AlphavantageDailyResponse.class);

        // ✅ Handle cases where no stock data is available
        if (response == null || response.getCandles() == null || response.getCandles().isEmpty()) {
            throw new StockQuoteServiceException("No stock data available from Alpha Vantage.");
        }

        // ✅ Filter and sort data
        return response.getCandles().entrySet().stream()
            .filter(entry -> !entry.getKey().isBefore(from) && !entry.getKey().isAfter(to))
            .map(entry -> {
                AlphavantageCandle candle = entry.getValue();
                candle.setDate(entry.getKey()); // Assign date manually
                return candle;
            })
            .sorted(Comparator.comparing(Candle::getDate)) // Sort in ascending order
            .collect(Collectors.toList());

        //   } catch (JsonProcessingException e) {
        //     throw new StockQuoteServiceException("Error parsing JSON response from Alpha Vantage API", e);
        // } catch (Exception e) {
        //     throw new RuntimeException("Unexpected error in AlphaVantageService", e);
        // }
        
        } catch (JsonProcessingException e) {
          throw new StockQuoteServiceException("Error parsing JSON response from Alpha Vantage API", e);
      } catch (Exception e) {
          throw new StockQuoteServiceException("Unexpected error in AlphaVantageService", e);
      }

      

  }
  private static ObjectMapper getObjectMapper() {
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    return objectMapper;
  }
  

  // TODO: CRIO_TASK_MODULE_ADDITIONAL_REFACTOR
  //  Implement the StockQuoteService interface as per the contracts. Call Alphavantage service
  //  to fetch daily adjusted data for last 20 years.wasdefrgthyjuki
  //  Refer to documentation here: https://www.alphavantage.co/documentation/
  //  --
  //  The implementation of this functions will be doing following tasks:
  //    1. Build the appropriate url to communicate with third-party.
  //       The url should consider startDate and endDate if it is supported by the provider.
  //    2. Perform third-party communication with the url prepared in step#1
  //    3. Map the response and convert the same to List<Candle>
  //    4. If the provider does not support startDate and endDate, then the implementation
  //       should also filter the dates based on startDate and endDate. Make sure that
  //       result contains the records for for startDate and endDate after filtering.
  //    5. Return a sorted List<Candle> sorted ascending based on Candle#getDate
  //  IMP: Do remember to write readable and maintainable code, There will be few functions like
  //    Checking if given date falls within provided date range, etc.
  //    Make sure that you write Unit tests for all such functions.
  //  Note:
  //  1. Make sure you use {RestTemplate#getForObject(URI, String)} else the test will fail.
  //  2. Run the tests using command below and make sure it passes:
  //    ./gradlew test --tests AlphavantageServiceTest
  //CHECKSTYLE:OFF
    //CHECKSTYLE:ON
  // TODO: CRIO_TASK_MODULE_ADDITIONAL_REFACTOR
  //  1. Write a method to create appropriate url to call Alphavantage service. The method should
  //     be using configurations provided in the {@link @application.properties}.
  //  2. Use this method in #getStockQuote.
  // TODO: CRIO_TASK_MODULE_EXCEPTIONS
  //   1. Update the method signature to match the signature change in the interface.
  //   2. Start throwing new StockQuoteServiceException when you get some invalid response from
  //      Alphavantage, or you encounter a runtime exception during Json parsing.
  //   3. Make sure that the exception propagates all the way from PortfolioManager, so that the
  //      external user's of our API are able to explicitly handle this exception upfront.
  //CHECKSTYLE:OFF

}

