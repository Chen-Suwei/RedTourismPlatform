package com.example.mapper.ticket;

import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface TicketStatisticsMapper {

    Map<String, Object> selectTotalSummary(@Param("scenicId") Integer scenicId,
                                           @Param("ticketTypeId") Integer ticketTypeId,
                                           @Param("dateStart") String dateStart,
                                           @Param("dateEnd") String dateEnd);

    List<Map<String, Object>> selectDailySummary(@Param("scenicId") Integer scenicId,
                                                 @Param("ticketTypeId") Integer ticketTypeId,
                                                 @Param("dateStart") String dateStart,
                                                 @Param("dateEnd") String dateEnd);

    List<Map<String, Object>> selectScenicSummary(@Param("scenicId") Integer scenicId,
                                                  @Param("ticketTypeId") Integer ticketTypeId,
                                                  @Param("dateStart") String dateStart,
                                                  @Param("dateEnd") String dateEnd);

    List<Map<String, Object>> selectTypeSummary(@Param("scenicId") Integer scenicId,
                                                @Param("ticketTypeId") Integer ticketTypeId,
                                                @Param("dateStart") String dateStart,
                                                @Param("dateEnd") String dateEnd);
}