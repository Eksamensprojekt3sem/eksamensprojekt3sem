package dk.ek.eksamensprojekt.registration;

import dk.ek.eksamensprojekt.account.AccountApi;
import dk.ek.eksamensprojekt.account.Role;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.member.MemberApi;
import dk.ek.eksamensprojekt.member.NewMember;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Samler oprettelsen af en konto og (for et medlem) selve medlemmet i én transaktion,
 * så account og member ikke behøver kende til hinanden.
 */
@Service
class RegistrationService {

    private final AccountApi accountApi;
    private final MemberApi memberApi;

    RegistrationService(AccountApi accountApi, MemberApi memberApi) {
        this.accountApi = accountApi;
        this.memberApi = memberApi;
    }

    @Transactional
    void register(RegisterRequest request) {
        if (request.role() == Role.MEMBER && request.member() == null) {
            throw new InvalidInputException("Som medlem skal du angive fødselsdato og adresse.");
        }
        if (request.role() == Role.PARENT && request.member() != null) {
            throw new InvalidInputException("Forældre opretter kun en konto og tilføjer børnene bagefter.");
        }

        Long accountId = accountApi.register(request.firstName(), request.lastName(),
                request.email(), request.password(), request.role());

        if (request.role() == Role.MEMBER) {
            RegisterRequest.MemberDetails details = request.member();
            memberApi.createMember(accountId, new NewMember(
                    request.firstName(), request.lastName(), details.birthDate(),
                    details.address(), details.postalCode(), details.city(), details.cpr()));
        }
    }
}
