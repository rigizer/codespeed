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
import com.d208.cs.common.exception.ServiceException;
import com.d208.cs.common.repository.category.CategoryRepository;
import com.d208.cs.common.repository.member.MemberRepository;
import com.d208.cs.common.repository.question.AnswerRepository;
import com.d208.cs.common.repository.question.IdCount;
import com.d208.cs.common.repository.question.QuestionBookmarkRepository;
import com.d208.cs.common.repository.question.QuestionLikeRepository;
import com.d208.cs.common.repository.question.QuestionRepository;
import com.d208.cs.common.util.StringUtils;
import com.d208.cs.common.util.board.BoardUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
                        .toList()
                    ,BoardUtils.pageRequestInit(
                        page
                        ,rowPerPage
                        ,setOrderBy(orderBy)
                        ,BoardUtils.ORDER_BY_DESC
                    )
                );
            }

            return toResponses(questions, member);
        } catch (RuntimeException e) {
            throw new ServiceException("글 목록 조회이(가) 실패했습니다", e);
        }
    }

    public Page<QuestionResponseDTO> getBookmarkHistory(Member member, int page, int rowPerPage) {
        memberRepository.findById(member.getId()).orElseThrow(() -> new ServiceException(HttpStatus.NOT_FOUND, "해당하는 사용자를 찾을 수 없습니다"));

        return toResponses(questionRepository.findAllByBookmark(
            member
            ,BoardUtils.pageRequestInit(
                page
                ,rowPerPage
                ,BoardUtils.SORT_BY_ID
                ,BoardUtils.ORDER_BY_DESC
            )
        ), member);
    }

    private Page<QuestionResponseDTO> toResponses(Page<Question> questions, Member member) {
        return new PageImpl<>(toResponses(questions.getContent(), member), questions.getPageable(), questions.getTotalElements());
    }

    /** 글마다 따로 조회하지 않도록 좋아요, 북마크, 답변 수를 한 번에 가져온다. */
    private List<QuestionResponseDTO> toResponses(List<Question> questions, Member member) {
        if (questions.isEmpty()) {
            return List.of();
        }
        Map<Integer, Integer> likeCounts = IdCount.toMap(questionLikeRepository.countByQuestions(questions));
        Map<Integer, Integer> bookmarkCounts = IdCount.toMap(questionBookmarkRepository.countByQuestions(questions));
        Map<Integer, Integer> answerCounts = IdCount.toMap(answerRepository.countByQuestions(questions));
        Set<Integer> liked = questionLikeRepository.findQuestionIdsByMember(questions, member);
        Set<Integer> bookmarked = questionBookmarkRepository.findQuestionIdsByMember(questions, member);

        return questions.stream()
                .map(question -> QuestionResponseDTO.builder()
                        .id(question.getId())
                        .isWriter(question.getMember().getId() == member.getId())
                        .memberNickname(question.getMember().getNickname())
                        .profileImg(question.getMember().getProfileImg())
                        .categoryId(question.getCategory().getId())
                        .title(question.getTitle())
                        .isDeleted(question.isDeleted())
                        .likeCnt(likeCounts.getOrDefault(question.getId(), 0))
                        .isLike(liked.contains(question.getId()))
                        .bookmarkCnt(bookmarkCounts.getOrDefault(question.getId(), 0))
                        .isBookmark(bookmarked.contains(question.getId()))
                        .answerCnt(answerCounts.getOrDefault(question.getId(), 0))
                        .build())
                .toList();
    }

    private String setOrderBy(int orderBy) {
        return switch (orderBy) {
            case 1 -> BoardUtils.SORT_BY_LIKE;
            case 2 -> BoardUtils.SORT_BY_BEST;
            default -> BoardUtils.SORT_BY_ID;
        };
    }

    @Override
    public QuestionResponseDTO getDetail(Member member, int id) {
        Question question = questionRepository.findById(id).orElseThrow(() -> new ServiceException("존재하지 않는 게시물입니다"));

        if (question.isDeleted()) {
            throw new ServiceException("삭제된 게시물입니다");
        }

        return toResponses(List.of(question), member).getFirst();
    }

    @Override
    public <T> int insert(Member member, T board) {
        if (!(board instanceof QuestionRequestDTO data)) {
            throw new TypeMismatchException("올바른 타입이(가) 아닙니다", QuestionRequestDTO.class);
        }
        Category category = categoryRepository.findById(data.getCategoryId()).orElseThrow(() -> new ServiceException("존재하지 않는 카테고리입니다"));

        try {
            Question question = new Question();
            question.setCategory(category);
            question.setTitle(data.getTitle());
            question.setMember(member);

            question = questionRepository.save(question);

            return question.getId();
        } catch (RuntimeException e) {
            throw new ServiceException("글 저장이(가) 실패했습니다", e);
        }
    }

    @Override
    public <T> int update(Member member, T board) {
        if (!(board instanceof QuestionRequestDTO data)) {
            throw new TypeMismatchException("올바른 타입이(가) 아닙니다", QuestionRequestDTO.class);
        }
        Category category = categoryRepository.findById(data.getCategoryId()).orElseThrow(() -> new ServiceException("존재하지 않는 카테고리입니다"));
        Question question = questionRepository.findById(data.getQuestionId()).orElseThrow(() -> new ServiceException("존재하지 않는 게시물입니다"));
        if (member.getId() != question.getMember().getId()) {
            throw new ServiceException("작성자가 아닙니다");
        }

        try {
            question.setCategory(category);
            question.setTitle(data.getTitle());

            questionRepository.save(question);

            return question.getId();
        } catch (RuntimeException e) {
            throw new ServiceException("글 수정이(가) 실패했습니다", e);
        }
    }

    @Override
    public void delete(Member member, int id) {
        Question question = questionRepository.findById(id).orElseThrow(() -> new ServiceException("존재하지 않는 게시물입니다"));
        if (member.getId() != question.getMember().getId()) {
            throw new ServiceException("작성자가 아닙니다");
        }

        try {
            questionRepository.delete(question);
        } catch (RuntimeException e) {
            throw new ServiceException("글 삭제이(가) 실패했습니다", e);
        }
    }

    public List<BestQuestionResponseDTO> bestQuestionByCategory() {
        List<Category> categories;
        try {
            categories = categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        } catch (RuntimeException e) {
            throw new ServiceException("카테고리 조회 중 오류가 발생했습니다", e);
        }

        return categories.stream()
                .map(category -> {
                    Question question = questionRepository.bestQuestionByCategoryId(category.getId()).orElseThrow(() -> new ServiceException("카테고리별 베스트 질문 조회 중 오류가 발생했습니다"));

                    return BestQuestionResponseDTO.builder()
                            .questionId(question.getId())
                            .categoryId(question.getCategory().getId())
                            .title(question.getTitle())
                            .build();
                })
                .toList();
    }

    public boolean questionLike(Member member, int id) {
        memberRepository.findByIdForUpdate(member.getId()); // 연속으로 눌러도 중복 저장되지 않도록 차례로 처리
        Question question = questionRepository.findById(id).orElseThrow(() -> new ServiceException("존재하지 않는 게시물입니다"));

        if (question.isDeleted()) {
            throw new ServiceException("삭제된 게시물입니다");
        }

        List<QuestionLike> likes = questionLikeRepository.findAllByQuestionAndMember(question, member);
        if (!likes.isEmpty()) {
            questionLikeRepository.deleteAll(likes);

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
        memberRepository.findByIdForUpdate(member.getId()); // 연속으로 눌러도 중복 저장되지 않도록 차례로 처리
        Question question = questionRepository.findById(id).orElseThrow(() -> new ServiceException("존재하지 않는 게시물입니다"));

        if (question.isDeleted()) {
            throw new ServiceException("삭제된 게시물입니다");
        }

        List<QuestionBookmark> bookmarks = questionBookmarkRepository.findAllByQuestionAndMember(question, member);
        if (!bookmarks.isEmpty()) {
            questionBookmarkRepository.deleteAll(bookmarks);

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
