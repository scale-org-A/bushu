package org.example.afd.module.product;

import lombok.extern.slf4j.Slf4j;
import org.example.afd.dto.OrderDTO;
import org.example.afd.model.Result;
import org.example.afd.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统一订单控制器
 * 支持购物订单和订阅订单
 */
@RestController
@Slf4j
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    /**
     * 创建订阅订单
     */
    @PostMapping("/api/v1/orders/subscription")
    public Result<Map<String, Object>> createSubscriptionOrder(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            Long planId = getLongValue(request, "planId");
            Integer months = getIntegerValue(request, "subscriptionMonths");
            if (months == null) {
                months = getIntegerValue(request, "months");
            }
            
            if (planId == null || months == null) {
                return Result.error("参数错误：planId和subscriptionMonths为必填项");
            }
            
            if (months <= 0 || months > 12) {
                return Result.error("订阅月数必须在1-12之间");
            }
            
            log.info("创建订阅订单请求: userId={}, planId={}, months={}", userId, planId, months);
            
            return orderService.createSubscriptionOrder(userId, planId, months);
            
        } catch (Exception e) {
            log.error("创建订阅订单失败", e);
            return Result.error("创建订单失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建商品订单
     */
    @PostMapping("/api/v1/orders/product")
    public Result<Map<String, Object>> createProductOrder(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            log.info("创建商品订单请求: userId={}, orderData={}", userId, request);
            
            return orderService.createProductOrder(userId, request);
            
        } catch (Exception e) {
            log.error("创建商品订单失败", e);
            return Result.error("创建订单失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建购物车订单
     */
    @PostMapping("/api/v1/orders/cart")
    public Result<Map<String, Object>> createCartOrder(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            log.info("创建购物车订单请求: userId={}, orderData={}", userId, request);
            
            return orderService.createCartOrder(userId, request);
            
        } catch (Exception e) {
            log.error("创建购物车订单失败", e);
            return Result.error("创建订单失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建购物订单（兼容老接口）
     */
    @PostMapping("/api/v1/orders/shopping")
    public Result<Map<String, Object>> createShoppingOrder(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> cartItems = (List<Map<String, Object>>) request.get("cartItems");
            Long addressId = getLongValue(request, "addressId");
            String orderNote = (String) request.get("orderNote");
            
            if (cartItems == null || cartItems.isEmpty()) {
                return Result.error("购物车不能为空");
            }
            
            log.info("创建购物订单请求: userId={}, cartItems={}, addressId={}", userId, cartItems.size(), addressId);
            
            return orderService.createShoppingOrder(userId, cartItems, addressId, orderNote);
            
        } catch (Exception e) {
            log.error("创建购物订单失败", e);
            return Result.error("创建订单失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户订单列表 - 新路径
     */
    @GetMapping("/api/v1/user/orders")
    public Result<Map<String, Object>> getUserOrdersList(
            @RequestParam(required = false) Integer orderType,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                log.warn("用户未登录，无法获取订单列表");
                return Result.error("用户未登录");
            }
            
            log.info("=== 收到获取用户订单列表请求 ===");
            log.info("请求参数: userId={}, orderType={}, status={}, page={}, size={}", 
                    userId, orderType, status, page, size);
            log.info("请求路径: /api/v1/user/orders");
            log.info("请求头中的userId: {}", userId);
            
            log.info("=== 调用OrderService.getUserOrders ===");
            Result<List<OrderDTO>> result = orderService.getUserOrders(userId, orderType, status, page, size);
            log.info("=== OrderService.getUserOrders 调用完成 ===");
            log.info("服务层返回结果: success={}, message={}", result.isSuccess(), result.getMessage());
            
            if (result.isSuccess()) {
                List<OrderDTO> orderList = result.getData();
                log.info("服务层返回订单数量: {}", orderList != null ? orderList.size() : 0);
                
                // 记录每个订单的基本信息
                if (orderList != null) {
                    for (int i = 0; i < orderList.size(); i++) {
                        OrderDTO order = orderList.get(i);
                        log.info("订单[{}]: orderNo={}, status={}, merchantName={}, orderItems={}", 
                                i, order.getOrderNo(), order.getStatus(), order.getMerchantName(),
                                order.getOrderItems() != null ? order.getOrderItems().size() : 0);
                    }
                }
                
                // 构造分页数据格式
                Map<String, Object> pageData = new HashMap<>();
                pageData.put("currentPage", page);
                pageData.put("size", size);
                pageData.put("orders", orderList != null ? orderList : new ArrayList<>());
                pageData.put("total", orderList != null ? orderList.size() : 0);
                pageData.put("totalPages", 1); // 暂时设为1页
                pageData.put("first", page == 1);
                pageData.put("last", true); // 暂时设为最后一页
                pageData.put("hasNext", false);
                pageData.put("hasPrevious", page > 1);
                
                log.info("=== 构造分页响应数据 ===");
                log.info("响应分页数据: page={}, size={}, total={}, orders={}", 
                        page, size, orderList != null ? orderList.size() : 0,
                        orderList != null ? orderList.size() : 0);
                
                log.info("=== 成功返回分页订单数据 ===");
                return Result.success(pageData);
            } else {
                log.error("服务层返回失败: {}", result.getMessage());
                return Result.error(result.getMessage());
            }
            
        } catch (Exception e) {
            log.error("=== 获取用户订单列表发生异常 ===", e);
            return Result.error("获取订单列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取订单详情
     */
    @GetMapping("/api/v1/orders/{orderNo}")
    public Result<OrderDTO> getOrderDetail(
            @PathVariable String orderNo,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            log.info("获取订单详情请求: userId={}, orderNo={}", userId, orderNo);
            
            return orderService.getOrderDetail(orderNo, userId);
            
        } catch (Exception e) {
            log.error("获取订单详情失败", e);
            return Result.error("获取订单详情失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户订单详情 - 新路径
     */
    @GetMapping("/api/v1/user/orders/{orderId}")
    public Result<OrderDTO> getUserOrderDetail(
            @PathVariable Long orderId,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            log.info("获取用户订单详情请求: userId={}, orderId={}", userId, orderId);
            
            return orderService.getUserOrderDetail(orderId, userId);
            
        } catch (Exception e) {
            log.error("获取用户订单详情失败", e);
            return Result.error("获取订单详情失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户订单列表（兼容老接口）
     */
    @GetMapping("/api/v1/orders")
    public Result<List<OrderDTO>> getUserOrders(
            @RequestParam(required = false) Integer orderType,
            @RequestParam(required = false) Integer orderStatus,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            log.info("获取用户订单列表请求: userId={}, orderType={}, orderStatus={}, page={}, size={}", 
                    userId, orderType, orderStatus, page, size);
            
            return orderService.getUserOrders(userId, orderType, orderStatus, page, size);
            
        } catch (Exception e) {
            log.error("获取用户订单列表失败", e);
            return Result.error("获取订单列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 取消订单
     */
    @PostMapping("/api/v1/orders/{orderNo}/cancel")
    public Result<Boolean> cancelOrder(
            @PathVariable String orderNo,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            log.info("取消订单请求: userId={}, orderNo={}", userId, orderNo);
            
            return orderService.cancelOrder(orderNo, userId);
            
        } catch (Exception e) {
            log.error("取消订单失败", e);
            return Result.error("取消订单失败: " + e.getMessage());
        }
    }

    /**
     * 取消订单 - 新路径
     */
    @PostMapping("/api/v1/user/orders/{orderId}/cancel")
    public Result<Void> cancelUserOrder(
            @PathVariable Long orderId,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            log.info("取消用户订单请求: userId={}, orderId={}", userId, orderId);
            
            Result<Boolean> result = orderService.cancelUserOrder(orderId, userId);
            if (result.isSuccess()) {
                return Result.success(null);
            } else {
                return Result.error(result.getMessage());
            }
            
        } catch (Exception e) {
            log.error("取消用户订单失败", e);
            return Result.error("取消订单失败: " + e.getMessage());
        }
    }
    
    /**
     * 确认收货
     */
    @PostMapping("/api/v1/orders/{orderNo}/confirm")
    public Result<Boolean> confirmOrder(
            @PathVariable String orderNo,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            log.info("确认收货请求: userId={}, orderNo={}", userId, orderNo);
            
            return orderService.confirmOrder(orderNo, userId);
            
        } catch (Exception e) {
            log.error("确认收货失败", e);
            return Result.error("确认收货失败: " + e.getMessage());
        }
    }

    /**
     * 确认收货 - 新路径
     */
    @PostMapping("/api/v1/user/orders/{orderId}/confirm")
    public Result<Void> confirmUserOrder(
            @PathVariable Long orderId,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            log.info("确认用户订单收货请求: userId={}, orderId={}", userId, orderId);
            
            Result<Boolean> result = orderService.confirmUserOrder(orderId, userId);
            if (result.isSuccess()) {
                return Result.success(null);
            } else {
                return Result.error(result.getMessage());
            }
            
        } catch (Exception e) {
            log.error("确认用户订单收货失败", e);
            return Result.error("确认收货失败: " + e.getMessage());
        }
    }

    /**
     * 删除订单 - 新路径
     */
    @DeleteMapping("/api/v1/user/orders/{orderId}")
    public Result<Void> deleteUserOrder(
            @PathVariable Long orderId,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            log.info("删除用户订单请求: userId={}, orderId={}", userId, orderId);
            
            Result<Boolean> result = orderService.deleteUserOrder(orderId, userId);
            if (result.isSuccess()) {
                return Result.success(null);
            } else {
                return Result.error(result.getMessage());
            }
            
        } catch (Exception e) {
            log.error("删除用户订单失败", e);
            return Result.error("删除订单失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取订单统计信息
     */
    @GetMapping("/api/v1/orders/statistics")
    public Result<Map<String, Object>> getOrderStatistics(
            @RequestParam(required = false) Integer orderType,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            log.info("获取订单统计请求: userId={}, orderType={}", userId, orderType);
            
            return orderService.getOrderStatistics(userId, orderType);
            
        } catch (Exception e) {
            log.error("获取订单统计失败", e);
            return Result.error("获取统计信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取商家的订单列表（增强版：支持搜索和筛选）
     * @param merchantId 商家ID
     * @param status 订单状态
     * @param keyword 搜索关键词（订单号、用户昵称、商品名称）
     * @param timeFilter 时间筛选（今天、昨天、本周、本月）
     * @param refundStatus 退款状态
     * @param page 页码
     * @param size 每页数量
     * @return 订单列表
     */
    @GetMapping("/api/orders/merchant")
    public Result<List<OrderDTO>> getMerchantOrders(
            @RequestParam Long merchantId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String timeFilter,
            @RequestParam(required = false) Integer refundStatus,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        try {
            log.info("获取商家订单列表 - 商家ID: {}, 状态: {}, 关键词: {}, 时间筛选: {}, 退款状态: {}, 页码: {}, 大小: {}", 
                     merchantId, status, keyword, timeFilter, refundStatus, page, size);
            
            // 参数验证
            if (merchantId == null || merchantId <= 0) {
                return Result.error("商家ID不能为空或无效");
            }
            
            if (page < 1) {
                page = 1;
            }
            if (size <= 0 || size > 100) {
                size = 20;
            }
            
            // 调用服务层获取订单列表
            Result<List<OrderDTO>> result = orderService.getMerchantOrdersWithFilter(
                merchantId, status, keyword, timeFilter, refundStatus, page, size);
            
            log.info("成功获取商家订单列表 - 结果: {}", result.isSuccess() ? "成功" : "失败");
            
            return result;
            
        } catch (Exception e) {
            log.error("获取商家订单列表失败", e);
            return Result.error("获取订单列表失败：" + e.getMessage());
        }
    }
    
    // 工具方法
    private Long getLongValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;
        if (value instanceof Long) return (Long) value;
        if (value instanceof Integer) return ((Integer) value).longValue();
        if (value instanceof String) return Long.parseLong((String) value);
        return null;
    }
    
    private Integer getIntegerValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;
        if (value instanceof Integer) return (Integer) value;
        if (value instanceof String) return Integer.parseInt((String) value);
        return null;
    }

    /**
     * 安全地从HttpServletRequest中获取userId
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        if (userIdObj == null) {
            return null;
        }
        
        if (userIdObj instanceof Integer) {
            return ((Integer) userIdObj).longValue();
        } else if (userIdObj instanceof Long) {
            return (Long) userIdObj;
        } else {
            // 尝试从字符串转换
            try {
                return Long.parseLong(userIdObj.toString());
            } catch (NumberFormatException e) {
                return null;
            }
        }
    }

    // ===== 新增：订单状态管理接口 =====
    
    @Autowired
    private org.example.afd.service.OrderStatusService orderStatusService;
    
    /**
     * 安全的订单状态变更（新增）
     * @param orderNo 订单号
     * @param request 包含targetStatus（目标状态）、reason（变更原因）、operatorId（操作员ID）
     * @return 是否成功
     */
    @PostMapping("/api/v1/orders/{orderNo}/status/change")
    public Result<Boolean> changeOrderStatusSafely(
            @PathVariable String orderNo,
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            Integer targetStatusCode = getIntegerValue(request, "targetStatus");
            String reason = (String) request.get("reason");
            Long operatorId = getLongValue(request, "operatorId");
            
            if (targetStatusCode == null) {
                return Result.error("目标状态不能为空");
            }
            
            if (operatorId == null) {
                operatorId = userId; // 默认使用当前用户作为操作员
            }
            
            log.info("安全订单状态变更请求: orderNo={}, targetStatus={}, reason={}, operatorId={}", 
                    orderNo, targetStatusCode, reason, operatorId);
            
            org.example.afd.enums.OrderStatus targetStatus = 
                org.example.afd.enums.OrderStatus.fromCode(targetStatusCode);
            
            return orderStatusService.changeOrderStatus(orderNo, targetStatus, reason, operatorId);
            
        } catch (Exception e) {
            log.error("安全订单状态变更失败", e);
            return Result.error("状态变更失败: " + e.getMessage());
        }
    }

    /**
     * 获取订单状态变更历史（新增）
     * @param orderNo 订单号
     * @return 状态变更历史列表
     */
    @GetMapping("/api/v1/orders/{orderNo}/status/history")
    public Result<List<Map<String, Object>>> getOrderStatusHistory(
            @PathVariable String orderNo,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            log.info("获取订单状态历史请求: orderNo={}, userId={}", orderNo, userId);
            
            Result<java.util.List<org.example.afd.entity.OrderStatusLog>> result = 
                orderStatusService.getOrderStatusHistory(orderNo);
            
            if (result.isSuccess()) {
                // 转换为Map格式返回给前端
                List<Map<String, Object>> historyList = new ArrayList<>();
                for (org.example.afd.entity.OrderStatusLog log : result.getData()) {
                    Map<String, Object> historyItem = new HashMap<>();
                    historyItem.put("logId", log.getLogId());
                    historyItem.put("orderNo", log.getOrderNo());
                    historyItem.put("fromStatus", log.getFromStatus());
                    historyItem.put("toStatus", log.getToStatus());
                    historyItem.put("reason", log.getReason());
                    historyItem.put("operatorId", log.getOperatorId());
                    historyItem.put("createTime", log.getCreateTime());
                    historyList.add(historyItem);
                }
                return Result.success(historyList);
            } else {
                return Result.error(result.getMessage());
            }
            
        } catch (Exception e) {
            log.error("获取订单状态历史失败", e);
            return Result.error("获取状态历史失败: " + e.getMessage());
        }
    }

    /**
     * 验证状态转换是否合法（新增）
     * @param orderNo 订单号
     * @param targetStatus 目标状态
     * @return 是否可以转换
     */
    @GetMapping("/api/v1/orders/{orderNo}/status/validate")
    public Result<Boolean> validateStatusTransition(
            @PathVariable String orderNo,
            @RequestParam Integer targetStatus,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            log.info("验证状态转换请求: orderNo={}, targetStatus={}, userId={}", 
                    orderNo, targetStatus, userId);
            
            org.example.afd.enums.OrderStatus targetStatusEnum = 
                org.example.afd.enums.OrderStatus.fromCode(targetStatus);
            
            return orderStatusService.validateStatusTransition(orderNo, targetStatusEnum);
            
        } catch (Exception e) {
            log.error("验证状态转换失败", e);
            return Result.error("验证失败: " + e.getMessage());
        }
    }

    /**
     * 获取订单下一步可能的状态（新增）
     * @param orderNo 订单号
     * @return 可能的状态列表
     */
    @GetMapping("/api/v1/orders/{orderNo}/status/next")
    public Result<List<Map<String, Object>>> getNextPossibleStatuses(
            @PathVariable String orderNo,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            log.info("获取下一步状态请求: orderNo={}, userId={}", orderNo, userId);
            
            Result<org.example.afd.enums.OrderStatus[]> result = 
                orderStatusService.getNextPossibleStatuses(orderNo);
            
            if (result.isSuccess()) {
                // 转换为Map格式返回给前端
                List<Map<String, Object>> statusList = new ArrayList<>();
                for (org.example.afd.enums.OrderStatus status : result.getData()) {
                    Map<String, Object> statusItem = new HashMap<>();
                    statusItem.put("code", status.getCode());
                    statusItem.put("name", status.getName());
                    statusItem.put("description", status.getDescription());
                    statusList.add(statusItem);
                }
                return Result.success(statusList);
            } else {
                return Result.error(result.getMessage());
            }
            
        } catch (Exception e) {
            log.error("获取下一步状态失败", e);
            return Result.error("获取下一步状态失败: " + e.getMessage());
        }
    }

    /**
     * 批量更新订单状态（新增）
     * @param request 包含orderNos（订单号数组）、targetStatus（目标状态）、reason（变更原因）、operatorId（操作员ID）
     * @return 成功更新的数量
     */
    @PostMapping("/api/v1/orders/batch/status/change")
    public Result<Integer> batchChangeOrderStatus(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = getUserIdFromRequest(httpRequest);
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            @SuppressWarnings("unchecked")
            List<String> orderNosList = (List<String>) request.get("orderNos");
            Integer targetStatusCode = getIntegerValue(request, "targetStatus");
            String reason = (String) request.get("reason");
            Long operatorId = getLongValue(request, "operatorId");
            
            if (orderNosList == null || orderNosList.isEmpty()) {
                return Result.error("订单号列表不能为空");
            }
            
            if (targetStatusCode == null) {
                return Result.error("目标状态不能为空");
            }
            
            if (operatorId == null) {
                operatorId = userId; // 默认使用当前用户作为操作员
            }
            
            String[] orderNos = orderNosList.toArray(new String[0]);
            
            log.info("批量更新订单状态请求: orderNos={}, targetStatus={}, reason={}, operatorId={}", 
                    orderNos.length, targetStatusCode, reason, operatorId);
            
            org.example.afd.enums.OrderStatus targetStatus = 
                org.example.afd.enums.OrderStatus.fromCode(targetStatusCode);
            
            return orderStatusService.batchChangeOrderStatus(orderNos, targetStatus, reason, operatorId);
            
        } catch (Exception e) {
            log.error("批量更新订单状态失败", e);
            return Result.error("批量更新失败: " + e.getMessage());
        }
    }
} 