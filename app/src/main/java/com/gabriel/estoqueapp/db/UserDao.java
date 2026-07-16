package com.gabriel.estoqueapp.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.gabriel.estoqueapp.model.User;

@Dao
public interface UserDao {

    @Insert
    long inserir(User user);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User buscarPorEmail(String email);
}
