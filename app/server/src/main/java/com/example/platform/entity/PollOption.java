package com.example.platform.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 投票选项实体类
 */
@Entity
@Table(name = "poll_options")
public class PollOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poll_id", nullable = false)
    @JsonIgnore
    private Poll poll;

    @Column(name = "poll_id", insertable = false, updatable = false)
    private Long pollId;

    @NotBlank
    @Size(min = 1, max = 200)
    @Column(nullable = false)
    private String label;

    @Column(name = "ord", nullable = false)
    private Integer ord;

    @OneToMany(mappedBy = "option", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Vote> votes = new ArrayList<>();

    // 构造函数
    public PollOption() {}

    public PollOption(String label, Integer ord) {
        this.label = label;
        this.ord = ord;
    }

    public PollOption(Poll poll, String label, Integer ord) {
        this.poll = poll;
        this.pollId = poll.getId();
        this.label = label;
        this.ord = ord;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Poll getPoll() {
        return poll;
    }

    public void setPoll(Poll poll) {
        this.poll = poll;
        this.pollId = poll != null ? poll.getId() : null;
    }

    public Long getPollId() {
        return pollId;
    }

    public void setPollId(Long pollId) {
        this.pollId = pollId;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public Integer getOrd() {
        return ord;
    }

    public void setOrd(Integer ord) {
        this.ord = ord;
    }

    public List<Vote> getVotes() {
        return votes;
    }

    public void setVotes(List<Vote> votes) {
        this.votes = votes;
    }

    // 业务方法
    /**
     * 获取该选项的投票数
     */
    public long getVoteCount() {
        return votes.size();
    }

    /**
     * 获取该选项的投票百分比
     */
    public double getVotePercentage() {
        if (poll == null) {
            return 0.0;
        }
        long totalVotes = poll.getTotalVotes();
        if (totalVotes == 0) {
            return 0.0;
        }
        return (double) getVoteCount() / totalVotes * 100.0;
    }

    /**
     * 检查用户是否投票给了这个选项
     */
    public boolean hasUserVoted(User user) {
        if (user == null) {
            return false;
        }
        return votes.stream().anyMatch(vote -> vote.getUserId().equals(user.getId()));
    }

    /**
     * 添加投票
     */
    public void addVote(Vote vote) {
        votes.add(vote);
        vote.setOption(this);
    }

    /**
     * 移除投票
     */
    public void removeVote(Vote vote) {
        votes.remove(vote);
        vote.setOption(null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PollOption that = (PollOption) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "PollOption{" +
                "id=" + id +
                ", pollId=" + pollId +
                ", label='" + label + '\'' +
                ", ord=" + ord +
                ", voteCount=" + getVoteCount() +
                '}';
    }
}