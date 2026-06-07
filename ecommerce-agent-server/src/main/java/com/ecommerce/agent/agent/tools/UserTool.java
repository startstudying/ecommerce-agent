package com.ecommerce.agent.agent.tools;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.entity.User;
import com.ecommerce.agent.entity.UserAddress;
import com.ecommerce.agent.security.UserContext;
import com.ecommerce.agent.service.UserAddressService;
import com.ecommerce.agent.service.UserService;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 用户工具 - 供Agent调用
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserTool {

    private final UserService userService;
    private final UserAddressService userAddressService;

    /**
     * 获取当前用户信息
     */
    @Tool("获取当前登录用户的基本信息")
    public String getUserInfo() {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "您尚未登录，请先登录";
            }
            User user = userService.getById(userId);
            if (user == null) {
                return "用户信息不存在";
            }
            return String.format("用户信息:\n- 昵称: %s\n- 手机号: %s\n- 会员等级: %s",
                    maskString(user.getNickname()),
                    maskPhone(user.getPhone()),
                    user.getMemberLevel());
        } catch (Exception e) {
            log.error("Get user info failed", e);
            return "获取用户信息失败: " + e.getMessage();
        }
    }

    /**
     * 获取用户地址列表
     */
    @Tool("获取当前用户的收货地址列表")
    public String getUserAddresses() {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "您尚未登录，请先登录";
            }
            List<UserAddress> addresses = userAddressService.getAddressesByUserId(userId);
            if (addresses == null || addresses.isEmpty()) {
                return "您还没有添加收货地址，请先添加地址";
            }

            StringBuilder sb = new StringBuilder("您的收货地址:\n");
            for (int i = 0; i < addresses.size(); i++) {
                UserAddress addr = addresses.get(i);
                sb.append(i + 1).append(". ")
                  .append(maskAddress(addr.getProvince() + addr.getCity() + addr.getDistrict() + addr.getDetailAddress()))
                  .append(" ").append(maskString(addr.getReceiverName()))
                  .append(" ").append(maskPhone(addr.getReceiverPhone()));
                if (Boolean.TRUE.equals(addr.getIsDefault())) {
                    sb.append(" [默认]");
                }
                sb.append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("Get user addresses failed", e);
            return "获取地址列表失败: " + e.getMessage();
        }
    }

    /**
     * 获取默认地址
     */
    @Tool("获取当前用户的默认收货地址")
    public String getDefaultAddress() {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "您尚未登录，请先登录";
            }
            UserAddress address = userAddressService.getDefaultAddress(userId);
            if (address == null) {
                return "您还没有设置默认地址，请先添加地址";
            }
            return String.format("默认地址:\n%s %s %s\n收件人: %s\n手机: %s",
                    maskAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress()),
                    maskString(address.getReceiverName()),
                    maskPhone(address.getReceiverPhone()));
        } catch (Exception e) {
            log.error("Get default address failed", e);
            return "获取默认地址失败: " + e.getMessage();
        }
    }

    /**
     * 检查用户是否已登录
     */
    public boolean isUserLoggedIn() {
        return UserContext.getCurrentUserId() != null;
    }

    /**
     * 获取当前用户ID
     */
    public Long getCurrentUserId() {
        return UserContext.getCurrentUserId();
    }

    // 脱敏辅助方法
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    private String maskString(String str) {
        if (str == null) return "";
        if (str.length() <= 1) return str;
        return str.charAt(0) + "**";
    }

    private String maskAddress(String address) {
        if (address == null) return "";
        if (address.length() <= 8) return address;
        return address.substring(0, 6) + "**" + address.substring(address.length() - 2);
    }
}
