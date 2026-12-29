package org.example.afd.module.user;

import org.example.afd.dto.AddressDTO;
import org.example.afd.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 用户地址相关接口的Controller
 */
@RestController
@RequestMapping("/api/v1/addresses")
public class AddressController {

    @Autowired
    private AddressService addressService;

    /**
     * 获取当前用户的地址列表
     * @return 地址列表
     */
    @GetMapping("")
    public List<AddressDTO> getAddressList() {
        Long userId = 1L; // 这里应该从当前登录用户中获取用户ID
        return addressService.getAddressList(userId);
    }

    /**
     * 获取地址详情
     * @param addressId 地址ID
     * @return 地址详情
     */
    @GetMapping("/{addressId}")
    public AddressDTO getAddress(@PathVariable Long addressId) {
        Long userId = 1L; // 这里应该从当前登录用户中获取用户ID
        return addressService.getAddress(userId, addressId);
    }

    /**
     * 获取默认地址
     * @return 默认地址
     */
    @GetMapping("/default")
    public AddressDTO getDefaultAddress() {
        Long userId = 1L; // 这里应该从当前登录用户中获取用户ID
        return addressService.getDefaultAddress(userId);
    }

    /**
     * 新增地址
     * @param address 地址信息
     * @return 操作结果
     */
    @PostMapping("")
    public Map<String, Object> addAddress(@RequestBody AddressDTO address) {
        Long userId = 1L; // 这里应该从当前登录用户中获取用户ID
        return addressService.addAddress(userId, address);
    }

    /**
     * 更新地址
     * @param addressId 地址ID
     * @param address 地址信息
     * @return 操作结果
     */
    @PutMapping("/{addressId}")
    public Map<String, Object> updateAddress(@PathVariable Long addressId, @RequestBody AddressDTO address) {
        Long userId = 1L; // 这里应该从当前登录用户中获取用户ID
        return addressService.updateAddress(userId, addressId, address);
    }

    /**
     * 删除地址
     * @param addressId 地址ID
     * @return 操作结果
     */
    @DeleteMapping("/{addressId}")
    public Map<String, Object> deleteAddress(@PathVariable Long addressId) {
        Long userId = 1L; // 这里应该从当前登录用户中获取用户ID
        return addressService.deleteAddress(userId, addressId);
    }

    /**
     * 设为默认地址
     * @param addressId 地址ID
     * @return 操作结果
     */
    @PutMapping("/{addressId}/default")
    public Map<String, Object> setDefaultAddress(@PathVariable Long addressId) {
        Long userId = 1L; // 这里应该从当前登录用户中获取用户ID
        return addressService.setDefaultAddress(userId, addressId);
    }
} 