package com.zqbee.service;

import com.zqbee.entity.FlowerCalendar;

import java.util.List;

public interface FlowerCalendarService {

    List<FlowerCalendar> getAllFlowerCalendars();

    List<FlowerCalendar> getFlowerCalendarsByMonth(Integer month);

    List<FlowerCalendar> getFlowerCalendarsByRegion(String region);

    FlowerCalendar createFlowerCalendar(FlowerCalendar flowerCalendar);

    FlowerCalendar updateFlowerCalendar(Long id, FlowerCalendar flowerCalendar);

    void deleteFlowerCalendar(Long id);

    void checkUpcomingFlowering();
}
