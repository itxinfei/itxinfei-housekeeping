package com.itxinfei.housekeeping.customer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.api.customer.dto.response.AddressBookResDTO;
import com.itxinfei.housekeeping.api.foundations.RegionApi;
import com.itxinfei.housekeeping.api.publics.MapApi;
import com.itxinfei.housekeeping.api.publics.dto.response.LocationResDTO;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.expcetions.ForbiddenOperationException;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.utils.BeanUtils;
import com.itxinfei.housekeeping.common.utils.CollUtils;
import com.itxinfei.housekeeping.common.utils.NumberUtils;
import com.itxinfei.housekeeping.common.utils.StringUtils;
import com.itxinfei.housekeeping.customer.mapper.AddressBookMapper;
import com.itxinfei.housekeeping.customer.model.domain.AddressBook;
import com.itxinfei.housekeeping.customer.model.dto.request.AddressBookPageQueryReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.AddressBookUpsertReqDTO;
import com.itxinfei.housekeeping.customer.service.IAddressBookService;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.mysql.utils.PageUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 地址薄 服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-07-06
 */
@Service
@Slf4j
public class AddressBookServiceImpl extends ServiceImpl<AddressBookMapper, AddressBook> implements IAddressBookService {
    @Resource
    private AddressBookMapper addressBookMapper;
    @Resource
    private MapApi mapApi;
    @Resource
    private RegionApi regionApi;

    /**
     * 地址薄新增
     *
     * @param addressBookUpsertReqDTO 插入更新地址薄
     */
    @Override
    public void add(AddressBookUpsertReqDTO addressBookUpsertReqDTO) {
        //当前用户id
        Long userId = UserContext.currentUserId();
        // 城市开通校验（CU-ADR-002）
        checkCityOpened(addressBookUpsertReqDTO.getCityCode());
        //如果新增地址设为默认，取消其他默认地址
        if (1 == addressBookUpsertReqDTO.getIsDefault()) {
            cancelDefault(userId);
        }

        AddressBook addressBook = BeanUtil.toBean(addressBookUpsertReqDTO, AddressBook.class);
        addressBook.setUserId(userId);

        //组装详细地址
        String completeAddress = addressBookUpsertReqDTO.getProvince() +
                addressBookUpsertReqDTO.getCity() +
                addressBookUpsertReqDTO.getCounty() +
                addressBookUpsertReqDTO.getAddress();

        //如果请求体中没有经纬度，需要调用第三方api根据详细地址获取经纬度
        if(ObjectUtil.isEmpty(addressBookUpsertReqDTO.getLocation())){
            //远程请求高德获取经纬度
            LocationResDTO locationDto = mapApi.getLocationByAddress(completeAddress);
            //经纬度(字符串格式：经度,纬度),经度在前，纬度在后
            String location = locationDto.getLocation();
            addressBookUpsertReqDTO.setLocation(location);
        }

        if(StringUtils.isNotEmpty(addressBookUpsertReqDTO.getLocation())) {
            // 经度
            addressBook.setLon(NumberUtils.parseDouble(addressBookUpsertReqDTO.getLocation().split(",")[0]));
            // 纬度
            addressBook.setLat(NumberUtils.parseDouble(addressBookUpsertReqDTO.getLocation().split(",")[1]));
        }
        addressBookMapper.insert(addressBook);
    }

    /**
     * 地址薄修改
     *
     * @param id                      地址薄id
     * @param addressBookUpsertReqDTO 插入更新地址薄
     */
    @Override
    @Transactional
    public void update(Long id, AddressBookUpsertReqDTO addressBookUpsertReqDTO) {
        // 归属校验：只能改自己的地址（GAP-SEC-001）
        AddressBook exist = addressBookMapper.selectById(id);
        if (ObjectUtil.isNull(exist) || !ObjectUtil.equal(exist.getUserId(), UserContext.currentUserId())) {
            throw new ForbiddenOperationException("地址不存在");
        }
        // 城市开通校验（CU-ADR-002）
        checkCityOpened(addressBookUpsertReqDTO.getCityCode());
        if (1 == addressBookUpsertReqDTO.getIsDefault()) {
            cancelDefault(UserContext.currentUserId());
        }

        AddressBook addressBook = BeanUtil.toBean(addressBookUpsertReqDTO, AddressBook.class);
        addressBook.setId(id);

        //调用第三方，根据地址获取经纬度坐标
        String completeAddress = addressBookUpsertReqDTO.getProvince() +
                addressBookUpsertReqDTO.getCity() +
                addressBookUpsertReqDTO.getCounty() +
                addressBookUpsertReqDTO.getAddress();
        //远程请求高德获取经纬度
        LocationResDTO locationDto = mapApi.getLocationByAddress(completeAddress);
        //经纬度(字符串格式：经度,纬度),经度在前，纬度在后
        String location = locationDto.getLocation();
        if(StringUtils.isNotEmpty(location)) {
            // 经度
            addressBook.setLon(NumberUtils.parseDouble(locationDto.getLocation().split(",")[0]));
            // 纬度
            addressBook.setLat(NumberUtils.parseDouble(locationDto.getLocation().split(",")[1]));
        }
        addressBookMapper.updateById(addressBook);
    }

    /**
     * 城市开通校验（CU-ADR-002）：cityCode 为空时兼容旧客户端不拦截；查询失败或列表为空时降级放行
     */
    private void checkCityOpened(String cityCode) {
        if (StringUtils.isEmpty(cityCode)) {
            return;
        }
        List<String> openedCityCodes;
        try {
            openedCityCodes = regionApi.activeCityCodes();
        } catch (Exception e) {
            log.warn("查询已开通城市失败，跳过城市校验", e);
            return;
        }
        if (CollUtils.isEmpty(openedCityCodes)) {
            return;
        }
        if (!openedCityCodes.contains(cityCode)) {
            throw new BadRequestException("当前城市暂未开通服务");
        }
    }

    /**
     * 取消默认
     *
     * @param userId 用户id
     */
    private void cancelDefault(Long userId) {
        LambdaUpdateWrapper<AddressBook> updateWrapper = Wrappers.<AddressBook>lambdaUpdate()
                .eq(AddressBook::getUserId, userId)
                .set(AddressBook::getIsDefault, 0);
        super.update(updateWrapper);
    }

    /**
     * 地址薄设为默认/取消默认
     *
     * @param userId 用户id
     * @param id   地址薄id
     * @param flag 是否为默认地址，0：否，1：是
     */
    @Override
    public void updateDefaultStatus(Long userId,Long id, Integer flag) {
        // 归属校验：只能操作自己的地址（GAP-SEC-001）
        AddressBook exist = addressBookMapper.selectById(id);
        if (ObjectUtil.isNull(exist) || !ObjectUtil.equal(exist.getUserId(), userId)) {
            throw new ForbiddenOperationException("地址不存在");
        }
        if (1 == flag) {
            //如果设默认地址，先把其他地址取消默认
            cancelDefault(userId);
        }

        AddressBook addressBook = new AddressBook();
        addressBook.setId(id);
        addressBook.setIsDefault(flag);
        addressBookMapper.updateById(addressBook);
    }

    @Override
    public AddressBookResDTO getOwnedDetail(Long id) {
        AddressBook addressBook = addressBookMapper.selectById(id);
        // 归属校验：只能查看自己的地址（GAP-SEC-001）
        if (ObjectUtil.isNull(addressBook) || !ObjectUtil.equal(addressBook.getUserId(), UserContext.currentUserId())) {
            throw new ForbiddenOperationException("地址不存在");
        }
        return BeanUtil.toBean(addressBook, AddressBookResDTO.class);
    }

    @Override
    public void removeOwnedByIds(List<Long> ids) {
        if (CollUtils.isEmpty(ids)) {
            return;
        }
        Long userId = UserContext.currentUserId();
        // 仅删除归属当前用户的地址，其余 id 忽略（GAP-SEC-001）
        List<Long> ownedIds = lambdaQuery()
                .select(AddressBook::getId)
                .eq(AddressBook::getUserId, userId)
                .in(AddressBook::getId, ids)
                .list()
                .stream()
                .map(AddressBook::getId)
                .collect(java.util.stream.Collectors.toList());
        if (CollUtils.isEmpty(ownedIds)) {
            return;
        }
        this.removeByIds(ownedIds);
    }

    /**
     * 分页查询
     *
     * @param addressBookPageQueryReqDTO 查询条件
     * @return 分页结果
     */
    @Override
    public PageResult<AddressBookResDTO> page(AddressBookPageQueryReqDTO addressBookPageQueryReqDTO) {
        Page<AddressBook> page = PageUtils.parsePageQuery(addressBookPageQueryReqDTO, AddressBook.class);

        LambdaQueryWrapper<AddressBook> queryWrapper = Wrappers.<AddressBook>lambdaQuery().eq(AddressBook::getUserId, UserContext.currentUserId());
        Page<AddressBook> serveTypePage = addressBookMapper.selectPage(page, queryWrapper);
        return PageUtils.toPage(serveTypePage, AddressBookResDTO.class);
    }

    /**
     * 获取默认地址
     *
     * @return 默认地址
     */
    @Override
    public AddressBookResDTO defaultAddress() {
        LambdaQueryWrapper<AddressBook> queryWrapper = Wrappers.<AddressBook>lambdaQuery()
                .eq(AddressBook::getUserId, UserContext.currentUserId())
                .eq(AddressBook::getIsDefault, 1);
        AddressBook addressBook = addressBookMapper.selectOne(queryWrapper);
        return BeanUtil.toBean(addressBook, AddressBookResDTO.class);
    }

    @Override
    public List<AddressBookResDTO> getByUserIdAndCity(Long userId, String city) {

        List<AddressBook> addressBooks = lambdaQuery()
                .eq(AddressBook::getUserId, userId)
                .eq(AddressBook::getCity, city)
                .list();
        if(CollUtils.isEmpty(addressBooks)) {
            return new ArrayList<>();
        }
        return BeanUtils.copyToList(addressBooks, AddressBookResDTO.class);
    }

    /**
     * 按客户查全部地址（不按城市过滤）：运营代客下单选择服务地址用。
     * 客户地址的 city 字段常为空，按城市过滤会漏掉全部记录。
     */
    @Override
    public List<AddressBookResDTO> listByUserId(Long userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        List<AddressBook> addressBooks = lambdaQuery()
                .eq(AddressBook::getUserId, userId)
                .list();
        if (CollUtils.isEmpty(addressBooks)) {
            return new ArrayList<>();
        }
        return BeanUtils.copyToList(addressBooks, AddressBookResDTO.class);
    }
}
