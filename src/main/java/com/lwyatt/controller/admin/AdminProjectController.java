package com.lwyatt.controller.admin;

import com.lwyatt.dto.ProjectForm;
import com.lwyatt.pojo.Project;
import com.lwyatt.service.ProjectImageStorageService;
import com.lwyatt.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/projects")
public class AdminProjectController {

    private final ProjectService projectService;
    private final ProjectImageStorageService imageStorageService;

    public AdminProjectController(ProjectService projectService,
                                  ProjectImageStorageService imageStorageService) {
        this.projectService = projectService;
        this.imageStorageService = imageStorageService;
    }
    //返回首页，携带所有项目，通过projectservice调用Mapper显示，blog页面同理
    @GetMapping({"", "/"})
    public String projectList(Model model) {
        model.addAttribute("projects", projectService.listProjects());
        //没有用
        model.addAttribute("adminView", "projects");
        return "admin/project-list";
    }

    @GetMapping("/new")
    public String createPage(Model model) {
        model.addAttribute("projectForm", new ProjectForm());
        model.addAttribute("isEdit", false);
        //没有用
        model.addAttribute("adminView", "projects");
        return "admin/project-form";
    }

    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable("id") Long id,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        //查找
        Project project = projectService.getById(id);
        if (project == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "项目不存在或已删除。");
            return "redirect:/admin/projects";
        }
        //转换
        model.addAttribute("projectForm", mapToForm(project));
        model.addAttribute("isEdit", true);
        //没有用
        model.addAttribute("adminView", "projects");
        return "admin/project-form";
    }

    @PostMapping("/save")
    public String saveProject(ProjectForm projectForm,
                              MultipartFile imageFile,
                              RedirectAttributes redirectAttributes) {
        //在html时候分出一个multipartfile
        //判断是否有值
        if (!StringUtils.hasText(projectForm.getTitle())
                || !StringUtils.hasText(projectForm.getSummary())
                || !StringUtils.hasText(projectForm.getGithubLink())) {
            redirectAttributes.addFlashAttribute("errorMessage", "标题、摘要和 GitHub 链接不能为空。");
            if (projectForm.getId() != null) {
                return "redirect:/admin/projects/" + projectForm.getId() + "/edit";
            }
            return "redirect:/admin/projects/new";
        }
        //处理图片
        String imagePath;
        try {
            imagePath = imageStorageService.storeProjectImage(imageFile, projectForm.getCurrentImagePath());
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            if (projectForm.getId() != null) {
                return "redirect:/admin/projects/" + projectForm.getId() + "/edit";
            }
            return "redirect:/admin/projects/new";
        }

        if (!StringUtils.hasText(imagePath)) {
            redirectAttributes.addFlashAttribute("errorMessage", "请上传项目封面图。");
            if (projectForm.getId() != null) {
                return "redirect:/admin/projects/" + projectForm.getId() + "/edit";
            }
            return "redirect:/admin/projects/new";
        }

        Project project = mapToProject(projectForm);
        //重新设置图片路径
        project.setImagePath(imagePath);

        if (projectForm.getId() == null) {
            projectService.createProject(project);
            redirectAttributes.addFlashAttribute("successMessage", "项目已创建。");
        } else {
            projectService.updateProject(project);
            redirectAttributes.addFlashAttribute("successMessage", "项目已更新。");
        }
        return "redirect:/admin/projects";
    }

    @PostMapping("/{id}/delete")
    public String deleteProject(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        //查找
        Project project = projectService.getById(id);
        if (project == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "项目不存在或已删除。");
            return "redirect:/admin/projects";
        }
        //删除图片
        imageStorageService.deleteByWebPath(project.getImagePath());
        //删除项目
        projectService.deleteProject(id);
        redirectAttributes.addFlashAttribute("successMessage", "项目已删除。");
        return "redirect:/admin/projects";
    }

    private ProjectForm mapToForm(Project project) {
        ProjectForm form = new ProjectForm();
        form.setId(project.getId());
        form.setTitle(project.getTitle());
        form.setSummary(project.getSummary());
        form.setGithubLink(project.getGithubLink());
        form.setCurrentImagePath(project.getImagePath());
        return form;
    }

    private Project mapToProject(ProjectForm form) {
        Project project = new Project();
        project.setId(form.getId());
        project.setTitle(form.getTitle() == null ? "" : form.getTitle().trim());
        project.setSummary(form.getSummary() == null ? "" : form.getSummary().trim());
        project.setGithubLink(form.getGithubLink() == null ? "" : form.getGithubLink().trim());
        return project;
    }
}
