package com.example.login.entity;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;


@Entity
@Data

public class ChatLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column
    private String userMessage;

    @Column
    private String botResponse;

    @Column
    private Integer response_time;

    @Column
    private Date createdAt;

    // Join
    @ManyToOne
    @JoinColumn(name="session_id")
    private ChatSession session;

}
