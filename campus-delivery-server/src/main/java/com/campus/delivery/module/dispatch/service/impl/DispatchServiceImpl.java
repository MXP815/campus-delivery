package com.campus.delivery.module.dispatch.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.delivery.module.dispatch.entity.DeliveryLocation;
import com.campus.delivery.module.dispatch.mapper.DeliveryLocationMapper;
import com.campus.delivery.module.dispatch.service.DispatchService;
import com.campus.delivery.module.order.service.OrderService;
import com.campus.delivery.module.user.entity.Merchant;
import com.campus.delivery.module.user.entity.Rider;
import com.campus.delivery.module.user.mapper.MerchantMapper;
import com.campus.delivery.module.user.mapper.RiderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class DispatchServiceImpl extends ServiceImpl<DeliveryLocationMapper, DeliveryLocation> implements DispatchService {

    @Resource
    private RiderMapper riderMapper;

    @Resource
    private MerchantMapper merchantMapper;

    @Resource
    private OrderService orderService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public Long findNearestRider(Double latitude, Double longitude) {
        List<Rider> riders = riderMapper.selectList(new LambdaQueryWrapper<Rider>()
                .eq(Rider::getStatus, 1));
        if (riders.isEmpty()) {
            return null;
        }
        Long nearestRiderId = null;
        double minDistance = Double.MAX_VALUE;
        for (Rider rider : riders) {
            if (rider.getLatitude() == null || rider.getLongitude() == null) {
                continue;
            }
            double distance = calculateDistance(latitude, longitude, rider.getLatitude(), rider.getLongitude());
            if (distance < minDistance) {
                minDistance = distance;
                nearestRiderId = rider.getId();
            }
        }
        return nearestRiderId;
    }

    @Override
    public void updateRiderLocation(Long riderId, Double latitude, Double longitude, String address) {
        Rider rider = riderMapper.selectById(riderId);
        if (rider == null) {
            return;
        }
        rider.setLatitude(latitude);
        rider.setLongitude(longitude);
        rider.setCurrentLocation(address);
        rider.setUpdatedAt(LocalDateTime.now());
        riderMapper.updateById(rider);
        DeliveryLocation location = new DeliveryLocation();
        location.setRiderId(riderId);
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        location.setAddress(address);
        location.setLocateTime(LocalDateTime.now());
        location.setCreatedAt(LocalDateTime.now());
        this.save(location);
        redisTemplate.opsForValue().set("rider:location:" + riderId, latitude + "," + longitude, 5, TimeUnit.MINUTES);
    }

    @Override
    public List<Rider> getAvailableRiders() {
        return riderMapper.selectList(new LambdaQueryWrapper<Rider>()
                .eq(Rider::getStatus, 1)
                .isNotNull(Rider::getLatitude)
                .isNotNull(Rider::getLongitude));
    }

    @Override
    public void autoDispatch(Long orderId) {
        var order = orderService.getOrderById(orderId);
        if (order == null || order.getMerchantId() == null) {
            return;
        }
        Merchant merchant = merchantMapper.selectById(order.getMerchantId());
        if (merchant == null || merchant.getAddress() == null) {
            return;
        }
        Double merchantLat = (Double) redisTemplate.opsForValue().get("merchant:geo:" + merchant.getId());
        Double merchantLng = (Double) redisTemplate.opsForValue().get("merchant:geo:" + merchant.getId() + ":lng");
        if (merchantLat == null || merchantLng == null) {
            return;
        }
        Long riderId = findNearestRider(merchantLat, merchantLng);
        if (riderId != null) {
            orderService.assignRider(orderId, riderId);
        }
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c * 1000;
    }
}
