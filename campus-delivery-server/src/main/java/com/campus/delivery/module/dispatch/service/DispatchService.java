package com.campus.delivery.module.dispatch.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.delivery.module.dispatch.entity.DeliveryLocation;
import com.campus.delivery.module.user.entity.Rider;

import java.util.List;

public interface DispatchService extends IService<DeliveryLocation> {

    Long findNearestRider(Double latitude, Double longitude);

    void updateRiderLocation(Long riderId, Double latitude, Double longitude, String address);

    List<Rider> getAvailableRiders();

    void autoDispatch(Long orderId);
}
