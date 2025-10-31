package com.example.demo.controller;

import com.example.demo.model.Product;
import com.example.demo.service.CategoryService;
import com.example.demo.service.ProductService;
import com.example.demo.service.ShopService;
import com.example.demo.service.SizeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService products;
    private final CategoryService categories;
    private final ShopService shops;
    private final SizeService sizes; // ✅ добавлено

    @GetMapping
    public String list(@RequestParam(required = false) String material,
                       @RequestParam(required = false) String sort,
                       Model model) {

        if (material != null && !material.isEmpty()) model.addAttribute("products", products.filterMaterial(material));
        else if ("asc".equals(sort)) model.addAttribute("products", products.sortAsc());
        else if ("desc".equals(sort)) model.addAttribute("products", products.sortDesc());
        else model.addAttribute("products", products.getAll());

        model.addAttribute("product", new Product());
        model.addAttribute("categories", categories.getAll());
        model.addAttribute("shops", shops.getAll());
        model.addAttribute("sizes", sizes.getAll()); // ✅ добавлено
        model.addAttribute("materialFilter", material);
        return "products";
    }


    @GetMapping("/details/{id}")
    @PreAuthorize("hasAnyRole('USER','MANAGER','ADMIN')")
    public String viewDetails(@PathVariable Long id, Model model) {
        var product = products.getById(id); // ✅ было service → стало products
        model.addAttribute("product", product);
        return "product-details";
    }



    @PostMapping
    public String save(@Valid @ModelAttribute("product") Product p, BindingResult r, Model model) {
        if (r.hasErrors()) {
            model.addAttribute("products", products.getAll());
            model.addAttribute("categories", categories.getAll());
            model.addAttribute("shops", shops.getAll());
            model.addAttribute("sizes", sizes.getAll());
            return "products";
        }
        try {
            products.save(p);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Ошибка при сохранении товара: " + e.getMessage());
            return "error";
        }
        return "redirect:/products";
    }

    @PostMapping("/delete-multiple")
    public String deleteMultiple(@RequestParam(value = "ids", required = false) Long[] ids) {
        if (ids != null) for (Long id : ids) products.delete(id);
        return "redirect:/products";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, Model model) {
        if (!products.delete(id)) {
            model.addAttribute("errorMessage", "Нельзя удалить товар: он есть в заказах.");
            return list(null, null, model);
        }
        return "redirect:/products";
    }

    @GetMapping("/view")
    public String view(@RequestParam(required = false) String material,
                       @RequestParam(required = false) String sort,
                       Model model) {
        if (material != null && !material.isEmpty()) model.addAttribute("products", products.filterMaterial(material));
        else if ("asc".equals(sort)) model.addAttribute("products", products.sortAsc());
        else if ("desc".equals(sort)) model.addAttribute("products", products.sortDesc());
        else model.addAttribute("products", products.getAll());

        model.addAttribute("materialFilter", material);
        return "products-view";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String editProductForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", products.getById(id));
        model.addAttribute("categories", categories.getAll());
        model.addAttribute("shops", shops.getAll());
        model.addAttribute("sizes", sizes.getAll()); // ✅ добавлено
        return "product-edit";
    }

    @PostMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateProduct(@PathVariable Long id,
                                @ModelAttribute Product product,
                                Model model) {
        try {
            products.update(id, product);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Ошибка при обновлении товара: " + e.getMessage());
            return "error";
        }
        return "redirect:/products";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrityError(Model model) {
        model.addAttribute("message", "Нельзя удалить товар, так как он участвует в заказах.");
        return "error";
    }
}
