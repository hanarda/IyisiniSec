using AutoMapper;
using IS.UserIAMService.Dtos;
using IS.UserIAMService.Entities;

namespace IS.UserIAMService.Mappings
{
    public class MappingProfile : Profile
    {
        public MappingProfile()
        {
            // FavoriteProduct
            CreateMap<FavoriteProduct, FavoriteProductDto>();
            CreateMap<CreateFavoriteProductDto, FavoriteProduct>();

            // DietaryPreference
            CreateMap<DietaryPreference, DietaryPreferenceDto>();
            CreateMap<CreateDietaryPreferenceDto, DietaryPreference>();
            CreateMap<UpdateDietaryPreferenceDto, DietaryPreference>();

            // UserDietaryPreference
            CreateMap<UserDietaryPreference, UserDietaryPreferenceDto>()
                .ForMember(dest => dest.PreferenceName, opt => opt.MapFrom(src => src.DietaryPreference.Name));
            CreateMap<CreateUserDietaryPreferenceDto, UserDietaryPreference>();
        }
    }
}
