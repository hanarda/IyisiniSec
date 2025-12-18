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
            CreateMap<FavoriteProduct, FavoriteProductDto>().ReverseMap();
            CreateMap<CreateFavoriteProductDto, FavoriteProduct>().ReverseMap();

            // DietaryPreference
            CreateMap<DietaryPreference, DietaryPreferenceDto>().ReverseMap();
            CreateMap<CreateDietaryPreferenceDto, DietaryPreference>().ReverseMap();
            CreateMap<UpdateDietaryPreferenceDto, DietaryPreference>().ReverseMap();

            // UserDietaryPreference
            CreateMap<UserDietaryPreference, UserDietaryPreferenceDto>()
                .ForMember(dest => dest.DietaryPreferenceId, opt => opt.MapFrom(src => src.DietaryPreferenceId))
                // Name alanýný alt nesneden çek (DietaryPreference.Name)
                .ForMember(dest => dest.Name, opt => opt.MapFrom(src => src.DietaryPreference.Name))
                // Description alanýný alt nesneden çek
                .ForMember(dest => dest.Description, opt => opt.MapFrom(src => src.DietaryPreference.Description))
                // Type alanýný alt nesneden çek
                .ForMember(dest => dest.Type, opt => opt.MapFrom(src => src.DietaryPreference.Type));

            CreateMap<CreateUserDietaryPreferenceDto, UserDietaryPreference>().ReverseMap();
        }
    }
}
