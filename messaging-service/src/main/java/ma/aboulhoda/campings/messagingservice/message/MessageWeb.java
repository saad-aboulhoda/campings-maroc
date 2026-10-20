package ma.aboulhoda.campings.messagingservice.message;

import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.messagingservice.message.converter.MessageConverter;
import ma.aboulhoda.campings.messagingservice.message.dto.request.MessageCreateRequestDto;
import ma.aboulhoda.campings.messagingservice.message.dto.response.MessageDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/conversations/{conversationId}/messages")
@RequiredArgsConstructor
public class MessageWeb {
    private final MessageService messageService;
    private final MessageConverter messageConverter;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Result<MessageDto> send(@PathVariable String conversationId, @Valid @RequestBody MessageCreateRequestDto dto) {
        return Result.created(messageConverter.convert(messageService.send(conversationId, dto.getContent())));
    }

    @GetMapping
    public Result<Page<MessageDto>> list(@PathVariable String conversationId, @PageableDefault(size = 50) Pageable pageable) {
        return Result.success(messageService.findByConversation(conversationId, pageable).map(messageConverter::convert));
    }
}
