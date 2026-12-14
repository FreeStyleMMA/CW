package com.coffeewriter.recipe;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coffeewriter.bean.Bean;
import com.coffeewriter.bean.BeanRepository;
import com.coffeewriter.exception.ResourceNotFoundException;
import com.coffeewriter.member.Member;
import com.coffeewriter.member.MemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final BeanRepository beanRepository;
    private final MemberRepository memberRepository;
    // ===========================
    // Recipe 작성

    public void writeRecipe(RecipeDTO request, Long memberPk) {

    	// MemberId 인증
    	
    	
        // Member DB 조회
        Member member = memberRepository.findById(
               memberPk
        ).orElseThrow(() ->
                new IllegalArgumentException(
                        "회원을 찾을 수 없습니다."                     
                )
        );


        // Bean 조회
        Bean bean;
        
        if (request.getBeanId() != null) {

            // 기존 Bean 선택
            bean = beanRepository.findById(request.getBeanId())
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Bean을 찾을 수 없습니다. beanId="
                        + request.getBeanId()
                    )
                );

        } else {

            // 새로운 Bean 직접 입력
            bean = new Bean();
            bean.setName(request.getBeanName());

            bean = beanRepository.save(bean);
        }


        // Recipe 생성
        Recipe recipe = Recipe.builder()
                .createdAt(LocalDateTime.now())

                // Member Entity 자체를 넣음
                .member(member)

                // Bean Entity 자체를 넣음
                .bean(bean)
                
                .dose(request.getDose())
                .grindingSize(request.getGrindingSize())
                .espressoOutput(request.getEspressoOutput())
                .extractSecond(request.getExtractSecond())
                .temperature(request.getTemperature())
                .ebr(request.getEbr())
                .rating(request.getRating())
                .note(request.getNote())
                .build(); 

        recipeRepository.save(recipe);
    }


    // ===========================
    // Recipe 목록 조회

    public List<RecipeDTO> getMyRecipes(Long memberPk) {

        List<Recipe> recipes =
                recipeRepository.findByMember_Id(memberPk);

        return recipes.stream()
                .map(this::convertToDTO)
                .toList();
    }


    // ===========================
    // Recipe 상세 조회

    public RecipeDTO getMyRecipeDetail(Long id,Long memberPk) {
    	
    	

        Recipe recipe = recipeRepository.findByIdAndMember_Id(id,memberPk)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "해당 레시피를 찾을 수 없습니다."
                        )
                );

        return convertToDTO(recipe);
    }


    // ===========================
    // Recipe 수정

    public RecipeDTO updateRecipe(
            Long id,
            RecipeDTO dto,
            Long memberPk) {

        Recipe recipe = recipeRepository.findByIdAndMember_Id(id,memberPk)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "레시피를 찾지 못했습니다. "
                               
                        )
                );


        // ===========================
        // Bean 변경

        if (dto.getBeanId() != null
                && (
                    recipe.getBean() == null
                    || !dto.getBeanId()
                            .equals(recipe.getBean().getId())
                )) {

            Bean bean = beanRepository.findById(
                    dto.getBeanId()
            ).orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Bean을 찾을 수 없습니다. beanId="
                            + dto.getBeanId()
                    )
            );

            recipe.setBean(bean);
        }


        // ===========================
        // 추출 정보 수정

        recipe.setDose(dto.getDose());

        recipe.setGrindingSize( dto.getGrindingSize() );

        recipe.setEspressoOutput( dto.getEspressoOutput());

        recipe.setExtractSecond( dto.getExtractSecond());

        recipe.setTemperature(dto.getTemperature());

        recipe.setEbr(dto.getEbr());

        recipe.setRating( dto.getRating());
        recipe.setNote( dto.getNote());
        
        return convertToDTO(recipe);
    }


    // ===========================
    // Recipe 삭제

    public void delete(Long id, Long memberPk) {

    	
        if (!recipeRepository.existsByIdAndMember_Id(id,memberPk)) {

            throw new ResourceNotFoundException(
                    "게시물을 삭제할 수 없습니다!" 
            );
        }
       
        recipeRepository.deleteById(id);
    }


    // ===========================
    // Entity → DTO

    private RecipeDTO convertToDTO(
            Recipe recipe) {

        return RecipeDTO.builder()
                .id(recipe.getId())
                .createdAt( recipe.getCreatedAt())

                // ===========================
                // Member Entity → memberId

                .memberId(
                        recipe.getMember() != null
                                ? recipe.getMember()
                                        .getMemberId()
                                : null
                )

                // ===========================
                // Bean Entity → beanId

                .beanId(
                        recipe.getBean() != null
                                ? recipe.getBean().getId()
                                : null
                )

                // Bean Entity → beanName

                .beanName(
                		recipe.getBean() != null
                                ? recipe.getBean().getName()
                                : null
                )

                // ===========================
                // 추출 정보
                .dose(recipe.getDose())

                .grindingSize(recipe.getGrindingSize())

                .espressoOutput( recipe.getEspressoOutput() )

                .extractSecond( recipe.getExtractSecond())

                .temperature(recipe.getTemperature())

                .ebr(recipe.getEbr())
               .rating(  recipe.getRating()   )
               .note(  recipe.getNote()   )
                .build();
    }
    
    @Transactional(readOnly = true)
    public List<RecipeDTO> getRecipesByBeanId(Long beanId) {
    	
        List<Recipe> recipes = recipeRepository
                .findByBeanIdOrderByCreatedAtDesc(beanId);
        
        return recipes.stream()
                .map(this::convertToDTO)
                .toList();
    }
}