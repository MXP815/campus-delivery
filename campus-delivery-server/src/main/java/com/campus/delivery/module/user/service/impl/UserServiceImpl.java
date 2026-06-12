package com.campus.delivery.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.delivery.common.BusinessException;
import com.campus.delivery.common.Constants;
import com.campus.delivery.config.JwtUtils;
import com.campus.delivery.module.user.dto.LoginDTO;
import com.campus.delivery.module.user.dto.MerchantRegisterDTO;
import com.campus.delivery.module.user.dto.RegisterDTO;
import com.campus.delivery.module.user.dto.RiderRegisterDTO;
import com.campus.delivery.module.user.entity.*;
import com.campus.delivery.module.user.mapper.*;
import com.campus.delivery.module.user.service.UserService;
import com.campus.delivery.module.user.vo.LoginVO;
import com.campus.delivery.module.user.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Resource
    private JwtUtils jwtUtils;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private StudentMapper studentMapper;

    @Resource
    private MerchantMapper merchantMapper;

    @Resource
    private RiderMapper riderMapper;

    @Override
    public LoginVO login(LoginDTO dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername())
                .eq(User::getUserType, dto.getUserType());
        User user = this.getOne(wrapper);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        String password = DigestUtils.md5DigestAsHex((dto.getPassword()).getBytes(StandardCharsets.UTF_8));
        if (!password.equals(user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        String token = jwtUtils.generateToken(user.getId(), user.getUserType());
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        loginVO.setUser(userVO);
        loginVO.setBalance(getBalance(user.getId(), user.getUserType()));
        return loginVO;
    }

    @Override
    public void register(RegisterDTO dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(DigestUtils.md5DigestAsHex(dto.getPassword().getBytes(StandardCharsets.UTF_8)));
        user.setPhone(dto.getPhone());
        user.setUserType(dto.getUserType());
        user.setNickname(dto.getNickname());
        user.setStatus(1);
        user.setCreatedAt(LocalDateTime.now());
        this.save(user);
        Long userId = user.getId();
        switch (dto.getUserType()) {
            case Constants.UserType.STUDENT:
                Student student = new Student();
                student.setUserId(userId);
                student.setBalance(BigDecimal.ZERO);
                student.setCreditScore(100);
                student.setCreatedAt(LocalDateTime.now());
                studentMapper.insert(student);
                break;
            case Constants.UserType.MERCHANT:
                Merchant merchant = new Merchant();
                merchant.setUserId(userId);
                merchant.setBalance(BigDecimal.ZERO);
                merchant.setStatus(0);
                merchant.setCreatedAt(LocalDateTime.now());
                merchantMapper.insert(merchant);
                break;
            case Constants.UserType.RIDER:
                Rider rider = new Rider();
                rider.setUserId(userId);
                rider.setBalance(BigDecimal.ZERO);
                rider.setStatus(0);
                rider.setTodayOrders(0);
                rider.setTodayIncome(BigDecimal.ZERO);
                rider.setCreatedAt(LocalDateTime.now());
                riderMapper.insert(rider);
                break;
        }
    }

    @Override
    public LoginVO getLoginInfo() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BusinessException("无法获取请求上下文");
        }
        HttpServletRequest request = attributes.getRequest();
        Long userId = (Long) request.getAttribute("userId");
        Integer userType = (Integer) request.getAttribute("userType");
        
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        LoginVO loginVO = new LoginVO();
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        loginVO.setUser(userVO);
        loginVO.setBalance(getBalance(userId, userType));
        return loginVO;
    }

    private BigDecimal getBalance(Long userId, Integer userType) {
        switch (userType) {
            case Constants.UserType.STUDENT:
                Student student = studentMapper.selectById(userId);
                return student != null ? student.getBalance() : BigDecimal.ZERO;
            case Constants.UserType.MERCHANT:
                Merchant merchant = merchantMapper.selectById(userId);
                return merchant != null ? merchant.getBalance() : BigDecimal.ZERO;
            case Constants.UserType.RIDER:
                Rider rider = riderMapper.selectById(userId);
                return rider != null ? rider.getBalance() : BigDecimal.ZERO;
            default:
                return BigDecimal.ZERO;
        }
    }

    @Override
    public void updateUser(User user) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BusinessException("无法获取请求上下文");
        }
        HttpServletRequest request = attributes.getRequest();
        Long userId = (Long) request.getAttribute("userId");
        
        User existingUser = this.getById(userId);
        if (existingUser == null) {
            throw new BusinessException("用户不存在");
        }
        
        if (user.getPhone() != null) {
            existingUser.setPhone(user.getPhone());
        }
        if (user.getNickname() != null) {
            existingUser.setNickname(user.getNickname());
        }
        
        this.updateById(existingUser);
    }

    @Override
    public void logout() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }
        HttpServletRequest request = attributes.getRequest();
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            redisTemplate.delete(token);
        }
    }

    @Override
    public void riderRegister(RiderRegisterDTO dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(DigestUtils.md5DigestAsHex(dto.getPassword().getBytes(StandardCharsets.UTF_8)));
        user.setPhone(dto.getPhone());
        user.setUserType(Constants.UserType.RIDER);
        user.setNickname(dto.getRiderName());
        user.setStatus(0);
        user.setCreatedAt(LocalDateTime.now());
        this.save(user);
        
        Long userId = user.getId();
        Rider rider = new Rider();
        rider.setUserId(userId);
        rider.setRiderName(dto.getRiderName());
        rider.setIdCardNo(dto.getIdCardNo());
        rider.setIdCardImage(dto.getIdCardImage());
        rider.setVehicleNo(dto.getVehicleNo());
        rider.setBalance(BigDecimal.ZERO);
        rider.setStatus(0);
        rider.setTodayOrders(0);
        rider.setTodayIncome(BigDecimal.ZERO);
        rider.setCreatedAt(LocalDateTime.now());
        riderMapper.insert(rider);
    }

    @Override
    public void merchantRegister(MerchantRegisterDTO dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(DigestUtils.md5DigestAsHex(dto.getPassword().getBytes(StandardCharsets.UTF_8)));
        user.setPhone(dto.getPhone());
        user.setUserType(Constants.UserType.MERCHANT);
        user.setNickname(dto.getShopName());
        user.setStatus(0);
        user.setCreatedAt(LocalDateTime.now());
        this.save(user);
        
        Long userId = user.getId();
        Merchant merchant = new Merchant();
        merchant.setUserId(userId);
        merchant.setMerchantName(dto.getMerchantName());
        merchant.setShopName(dto.getShopName());
        merchant.setAddress(dto.getAddress());
        merchant.setLicenseNo(dto.getLicenseNo());
        merchant.setLicenseImage(dto.getLicenseImage());
        merchant.setBalance(BigDecimal.ZERO);
        merchant.setStatus(0);
        merchant.setCategory(dto.getCategory());
        merchant.setDescription(dto.getDescription());
        merchant.setCreatedAt(LocalDateTime.now());
        merchantMapper.insert(merchant);
    }

    @Override
    public BigDecimal recharge(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("充值金额必须大于0");
        }
        
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BusinessException("无法获取请求上下文");
        }
        HttpServletRequest request = attributes.getRequest();
        Long userId = (Long) request.getAttribute("userId");
        Integer userType = (Integer) request.getAttribute("userType");
        
        switch (userType) {
            case Constants.UserType.STUDENT:
                Student student = studentMapper.selectById(userId);
                if (student == null) {
                    throw new BusinessException("学生信息不存在");
                }
                BigDecimal studentBalance = student.getBalance() != null ? student.getBalance() : BigDecimal.ZERO;
                student.setBalance(studentBalance.add(amount));
                student.setUpdatedAt(LocalDateTime.now());
                studentMapper.updateById(student);
                return student.getBalance();
                
            case Constants.UserType.MERCHANT:
                Merchant merchant = merchantMapper.selectById(userId);
                if (merchant == null) {
                    throw new BusinessException("商家信息不存在");
                }
                BigDecimal merchantBalance = merchant.getBalance() != null ? merchant.getBalance() : BigDecimal.ZERO;
                merchant.setBalance(merchantBalance.add(amount));
                merchant.setUpdatedAt(LocalDateTime.now());
                merchantMapper.updateById(merchant);
                return merchant.getBalance();
                
            case Constants.UserType.RIDER:
                Rider rider = riderMapper.selectById(userId);
                if (rider == null) {
                    throw new BusinessException("骑手信息不存在");
                }
                BigDecimal riderBalance = rider.getBalance() != null ? rider.getBalance() : BigDecimal.ZERO;
                rider.setBalance(riderBalance.add(amount));
                rider.setUpdatedAt(LocalDateTime.now());
                riderMapper.updateById(rider);
                return rider.getBalance();
                
            default:
                throw new BusinessException("未知用户类型");
        }
    }
}
