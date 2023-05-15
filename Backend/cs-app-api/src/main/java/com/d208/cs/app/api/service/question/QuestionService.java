package com.d208.cs.app.api.service.question;

import com.d208.cs.app.api.dto.request.question.QuestionRequestDTO;
import com.d208.cs.app.api.dto.response.question.BestQuestionResponseDTO;
import com.d208.cs.app.api.dto.response.question.QuestionResponseDTO;
import com.d208.cs.app.api.service.BoardServiceWithFilter;
import com.d208.cs.common.entity.category.Category;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.entity.question.Question;
import com.d208.cs.common.entity.question.QuestionBookmark;
import com.d208.cs.common.entity.question.QuestionLike;
import com.d208.cs.common.repository.category.CategoryRepository;
import com.d208.cs.common.repository.member.MemberRepository;
import com.d208.cs.common.repository.question.AnswerRepository;
import com.d208.cs.common.repository.question.QuestionBookmarkRepository;
import com.d208.cs.common.repository.question.QuestionLikeRepository;
import com.d208.cs.common.repository.question.QuestionRepository;
import com.d208.cs.common.util.StringUtils;
import com.d208.cs.common.util.board.BoardUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class QuestionService implements BoardServiceWithFilter {
    private final QuestionRepository questionRepository;
    private final QuestionLikeRepository questionLikeRepository;
    private final QuestionBookmarkRepository questionBookmarkRepository;
    private final CategoryRepository categoryRepository;
    private final AnswerRepository answerRepository;
    private final MemberRepository memberRepository;

    @Override
    public Page<QuestionResponseDTO> getList(Member member, int page, int rowPerPage, int orderBy, String categoryFilter) {
        try {
            Page<Question> questions;
            if (StringUtils.isNullOrEmpty(categoryFilter) == true) {
                // 특정한 카테고리 지정없이, 전체 카테고리를 대상으로 조회하는 경우
                questions = questionRepository.findAllByAllCategory(
                    BoardUtils.pageRequestInit(
                        page
                        ,rowPerPage
                        ,setOrderBy(orderBy)
                        ,BoardUtils.ORDER_BY_DESC
                    )
                );
            } else {
                // 특정 카테고리들에 대해 지정하여 조회하는 경우
                questions = questionRepository.findAllByCategoryIdIn(
                     Arrays.asList(
                             categoryFilter
                                    .trim()
                                    .replace(" ", "")
                                    .split(",")
                        ).stream()
                        .map(i -> Integer.parseInt(i))
                        .collect(Collectors.toList())
                    ,BoardUtils.pageRequestInit(
                        page
                        ,rowPerPage
                        ,setOrderBy(orderBy)
                        ,BoardUtils.ORDER_BY_DESC
                    )
                );
            }

            return questions.map(question -> {
                int likeCnt = Long.valueOf(questionLikeRepository.countByQuestion(question)).intValue();
                Optional<QuestionLike> questionLike = questionLikeRepository.findByQuestionAndMember(question, member);

                int bookmarkCnt = Long.valueOf(questionBookmarkRepository.countByQuestion(question)).intValue();
                Optional<QuestionBookmark> questionBookmark = questionBookmarkRepository.findByQuestionAndMember(question, member);

                int answerCnt = answerRepository.countByQuestion(question);

                return QuestionResponseDTO.builder()
                        .id(question.getId())
                        .isWriter(question.getMember().getId() == member.getId())
                        .memberNickname(question.getMember().getNickname())
                        .profileImg(question.getMember().getProfileImg())
                        .categoryId(question.getCategory().getId())
                        .title(question.getTitle())
                        .isDeleted(question.isDeleted())
                        .likeCnt(likeCnt)
                        .isLike(questionLike.isPresent())
                        .bookmarkCnt(bookmarkCnt)
                        .isBookmark(questionBookmark.isPresent())
                        .answerCnt(answerCnt)
                        .build();
            });
        } catch (RuntimeException e) {
            throw new RuntimeException("글 목록 조회이(가) 실패했습니다");
        }
    }

    public Page<QuestionResponseDTO> getBookmarkHistory(Member member, int page, int rowPerPage) {
        memberRepository.findById(member.getId()).orElseThrow(() -> {
            throw new NoSuchElementException("해당하는 사용자를 찾을 수 없습니다");
        });

        return questionRepository.findAllByBookmark(
            member
            ,BoardUtils.pageRequestInit(
                page
                ,rowPerPage
                ,BoardUtils.SORT_BY_ID
                ,BoardUtils.ORDER_BY_DESC
            )
        ).map(question -> {
            int likeCnt = Long.valueOf(questionLikeRepository.countByQuestion(question)).intValue();
            Optional<QuestionLike> questionLike = questionLikeRepository.findByQuestionAndMember(question, member);

            int bookmarkCnt = Long.valueOf(questionBookmarkRepository.countByQuestion(question)).intValue();
            Optional<QuestionBookmark> questionBookmark = questionBookmarkRepository.findByQuestionAndMember(question, member);

            int answerCnt = answerRepository.countByQuestion(question);

            return QuestionResponseDTO.builder()
                    .id(question.getId())
                    .isWriter(question.getMember().getId() == member.getId())
                    .memberNickname(question.getMember().getNickname())
                    .profileImg(question.getMember().getProfileImg())
                    .categoryId(question.getCategory().getId())
                    .title(question.getTitle())
                    .isDeleted(question.isDeleted())
                    .likeCnt(likeCnt)
                    .isLike(questionLike.isPresent())
                    .bookmarkCnt(bookmarkCnt)
                    .isBookmark(questionBookmark.isPresent())
                    .answerCnt(answerCnt)
                    .build();
        });
    }

    private String setOrderBy(int orderBy) {
        switch (orderBy) {
            case 1 -> {
                return BoardUtils.SORT_BY_LIKE;
            }
            case 2 -> {
                return BoardUtils.SORT_BY_BEST;
            }
            default -> {
                return BoardUtils.SORT_BY_ID;
            }
        }
    }

    @Override
    public QuestionResponseDTO getDetail(Member member, int id) {
        Question question = questionRepository.findById(id).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 게시물입니다");
        });

        if (question.isDeleted()) {
            throw new RuntimeException("삭제된 게시물입니다");
        }

        int likeCnt = Long.valueOf(questionLikeRepository.countByQuestion(question)).intValue();
        Optional<QuestionLike> questionLike = questionLikeRepository.findByQuestionAndMember(question, member);

        int bookmarkCnt = Long.valueOf(questionBookmarkRepository.countByQuestion(question)).intValue();
        Optional<QuestionBookmark> questionBookmark = questionBookmarkRepository.findByQuestionAndMember(question, member);

        int answerCnt = answerRepository.countByQuestion(question);

        return QuestionResponseDTO.builder()
                .id(question.getId())
                .isWriter(question.getMember().getId() == member.getId())
                .memberNickname((question.getMember().getNickname()))
                .profileImg(question.getMember().getProfileImg())
                .categoryId(question.getCategory().getId())
                .title(question.getTitle())
                .isDeleted(question.isDeleted())
                .likeCnt(likeCnt)
                .isLike(questionLike.isPresent())
                .bookmarkCnt(bookmarkCnt)
                .isBookmark(questionBookmark.isPresent())
                .answerCnt(answerCnt)
                .build();
    }

    @Override
    public <T> int insert(Member member, T board) {
        if (board instanceof QuestionRequestDTO == false) {
            throw new TypeMismatchException("올바른 타입이(가) 아닙니다", QuestionRequestDTO.class);
        }

        QuestionRequestDTO data = (QuestionRequestDTO) board;
        Category category = categoryRepository.findById(data.getCategoryId()).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 카테고리입니다");
        });

        try {
            Question question = new Question();
            question.setCategory(category);
            question.setTitle(data.getTitle());
            question.setMember(member);

            question = questionRepository.save(question);

            return question.getId();
        } catch (RuntimeException e) {
            throw new RuntimeException("글 저장이(가) 실패했습니다");
        }
    }

    @Override
    public <T> int update(Member member, T board) {
        if (board instanceof QuestionRequestDTO == false) {
            throw new TypeMismatchException("올바른 타입이(가) 아닙니다", QuestionRequestDTO.class);
        }

        QuestionRequestDTO data = (QuestionRequestDTO) board;
        Category category = categoryRepository.findById(data.getCategoryId()).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 카테고리입니다");
        });
        Question question = questionRepository.findById(data.getQuestionId()).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 게시물입니다");
        });
        if (member.getId() != question.getMember().getId()) {
            throw new RuntimeException("작성자가 아닙니다");
        }

        try {
            question.setCategory(category);
            question.setTitle(data.getTitle());

            questionRepository.save(question);

            return question.getId();
        } catch (RuntimeException e) {
            throw new RuntimeException("글 수정이(가) 실패했습니다");
        }
    }

    @Override
    public void delete(Member member, int id) {
        Question question = questionRepository.findById(id).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 게시물입니다");
        });
        if (member.getId() != question.getMember().getId()) {
            throw new RuntimeException("작성자가 아닙니다");
        }

        try {
            questionRepository.delete(question);
        } catch (RuntimeException e) {
            throw new RuntimeException("글 삭제이(가) 실패했습니다");
        }
    }

    public List<BestQuestionResponseDTO> bestQuestionByCategory() {
        List<Category> categories;
        try {
            categories = categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        } catch (RuntimeException e) {
            throw new RuntimeException("카테고리 조회 중 오류가 발생했습니다");
        }

        return categories.stream()
                .map(category -> {
                    Question question = questionRepository.bestQuestionByCategoryId(category.getId()).orElseThrow(() -> {
                        throw new RuntimeException("카테고리별 베스트 질문 조회 중 오류가 발생했습니다");
                    });

                    return BestQuestionResponseDTO.builder()
                            .questionId(question.getId())
                            .categoryId(question.getCategory().getId())
                            .title(question.getTitle())
                            .build();
                })
                .collect(Collectors.toList());
    }

    public boolean questionLike(Member member, int id) {
        Question question = questionRepository.findById(id).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 게시물입니다");
        });

        if (question.isDeleted()) {
            throw new RuntimeException("삭제된 게시물입니다");
        }

        Optional<QuestionLike> like = questionLikeRepository.findByQuestionAndMember(question, member);
        if (like.isPresent()) {
            questionLikeRepository.delete(like.get());

            return false;
        } else {
            QuestionLike questionLike = new QuestionLike();
            questionLike.setMember(member);
            questionLike.setQuestion(question);
            questionLikeRepository.save(questionLike);

            return true;
        }
    }

    public boolean questionBookmark(Member member, int id) {
        Question question = questionRepository.findById(id).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 게시물입니다");
        });

        if (question.isDeleted()) {
            throw new RuntimeException("삭제된 게시물입니다");
        }

        Optional<QuestionBookmark> bookmark = questionBookmarkRepository.findByQuestionAndMember(question, member);
        if (bookmark.isPresent()) {
            questionBookmarkRepository.delete(bookmark.get());

            return false;
        } else {
            QuestionBookmark questionBookmark = new QuestionBookmark();
            questionBookmark.setMember(member);
            questionBookmark.setQuestion(question);
            questionBookmarkRepository.save(questionBookmark);

            return true;
        }
    }
}
