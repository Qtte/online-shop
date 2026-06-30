package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.mapper.AddressMapper;
import com.sky.service.AddressBookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class AddressBookServiceImpl implements AddressBookService {
    @Autowired
    private AddressMapper addressBookMapper;

    /**
     * 条件查询
     *
     * @param addressBook
     * @return
     */
    public List<AddressBook> list(AddressBook addressBook) {
        return addressBookMapper.list(addressBook);
    }

    /**
     * 新增地址
     *
     * @param addressBook
     */
    public void save(AddressBook addressBook) {
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBookMapper.insert(addressBook);
    }

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    public AddressBook getById(Long id) {
        AddressBook addressBook;
        if ("admin".equals(BaseContext.getCurrentRole())) {
            addressBook = addressBookMapper.getById(id);
        } else {
            addressBook = addressBookMapper.getByIdAndUserId(id, BaseContext.getCurrentId());
        }
        return addressBook;
    }

    /**
     * 根据id修改地址
     *
     * @param addressBook
     */
    public void update(AddressBook addressBook) {
        if ("admin".equals(BaseContext.getCurrentRole())) {
            addressBookMapper.update(addressBook);
        } else {
            addressBook.setUserId(BaseContext.getCurrentId());
            addressBookMapper.updateByIdAndUserId(addressBook);
        }
    }

    /**
     * 根据id删除地址
     *
     * @param id
     */
    public void deleteById(Long id) {
        if ("admin".equals(BaseContext.getCurrentRole())) {
            addressBookMapper.deleteById(id);
        } else {
            addressBookMapper.deleteByIdAndUserId(id, BaseContext.getCurrentId());
        }
    }

}
