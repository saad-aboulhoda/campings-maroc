package ma.aboulhoda.campings.messagingservice.conversation;

import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.messagingservice.conversation.converter.ConversationConverter;
import ma.aboulhoda.campings.messagingservice.conversation.dto.request.ConversationCreateRequestDto;
import ma.aboulhoda.campings.messagingservice.conversation.dto.response.ConversationDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/conversations")
@RequiredArgsConstructor
public class ConversationWeb {
    private final ConversationService conversationService;
    private final ConversationConverter conversationConverter;

    @PostMapping
    public Result<ConversationDto> open(@Valid @RequestBody ConversationCreateRequestDto dto) {
        return Result.success(conversationConverter.convert(conversationService.openForReservation(dto.getReservationId())));
    }

    @GetMapping
    public Result<Page<ConversationDto>> mine(@PageableDefault(size = 20) Pageable pageable) {
        return Result.success(conversationConverter.convert(conversationService.findMine(pageable)));
    }

    @GetMapping("/{id}")
    public Result<ConversationDto> findById(@PathVariable String id) {
        return Result.success(conversationConverter.convert(conversationService.findForParticipant(id)));
    }
}
