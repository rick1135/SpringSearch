package com.rick1135.SpringSearch.dto;

public record GupyJobDTO(
        Integer id,
        String name,
        String jobUrl,
        String publishedDate,
        CompanyDTO company
) {}
