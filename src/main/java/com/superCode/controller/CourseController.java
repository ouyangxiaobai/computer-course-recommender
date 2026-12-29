/**
 *
 */
package com.superCode.controller;


import club.codeapes.web.core.annotation.MethodInfo;
import club.codeapes.web.core.annotation.ModuleInfo;
import club.codeapes.web.core.controller.BaseController;
import com.superCode.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;


/**
 * <p>Title: 课程控制层</p>
 * <p>Description: 主要控制增删改查操作</p>
 *
 *
 * <p>CreateDate:01-13 15:21:43</p>
 *
 *
 */
@ModuleInfo(name = "课程")
@Controller
@RequestMapping("/course")
public class CourseController extends BaseController {

    @Autowired
    private CourseService courseService;

    @MethodInfo(name = "课程 - 新建", log = true, logContent = "新建操作：")
    @RequestMapping(value = "/add.do", method = RequestMethod.POST)
    public @ResponseBody
    Map<String, Object> add(HttpServletRequest request) throws Exception {
        Map<String, Object> params = getParams(request);
        courseService.add(params);
        params.put("success", true);
        params.put("msg", "操作成功");
        return params;
    }

    @MethodInfo(name = "课程 - 新建页面")
    @RequestMapping(value = "/add")
    public String addPage(HttpServletRequest request, ModelMap params) throws Exception {
        resetModel(params, request);
        return "admin/course_add";
    }

    @MethodInfo(name = "课程 - 删除", log = true, logContent = "删除数据：编号[ {id} ] 名称[ {name} ]")
    @RequestMapping(value = "/delete.do", method = RequestMethod.POST)
    public @ResponseBody
    Map<String, Object> delete(HttpServletRequest request, long id, String name) throws Exception {
        Map<String, Object> params = getParams(request);
        courseService.deleteById(id);
        params.put("success", true);
        params.put("msg", "操作成功");
        return params;
    }

    @MethodInfo(name = "课程 - 详情页面")
    @RequestMapping(value = "/detail")
    public String detailPage(HttpServletRequest request, ModelMap params, long course_id) throws Exception {
        params.put("detail", courseService.getMapById(course_id));
        return "course_detail";
    }
    
    /*@MethodInfo(name = "课程 - 节列表页面")
    @RequestMapping(value = "/section_list")
    public String sectionListPage(HttpServletRequest request,ModelMap params,long id)throws Exception {
        params.put("detail", courseService.getMapById(id));
        return "admin/course_section_index";
    }*/

    @MethodInfo(name = "课程 - 编辑", log = true, logContent = "编辑对象：")
    @RequestMapping(value = "/edit.do", method = RequestMethod.POST)
    public @ResponseBody
    Map<String, Object> edit(HttpServletRequest request) throws Exception {
        Map<String, Object> params = getParams(request);
        courseService.update(params);
        params.put("success", true);
        params.put("msg", "操作成功");
        return params;
    }

    @MethodInfo(name = "课程 - 编辑页面")
    @RequestMapping(value = "/edit")
    public String editPage(HttpServletRequest request, ModelMap params, long id) throws Exception {
        params.put("detail", courseService.getMapById(id));
        return "admin/course_edit";
    }

    @MethodInfo(name = "课程 - 首页")
    @RequestMapping(value = "/index")
    public String indexPage(HttpServletRequest request, ModelMap params) throws Exception {
        resetModel(params, request);
        return "course/index";
    }


    @MethodInfo(name = "课程 - 查询列表")
    @RequestMapping(value = "/queryList.do", method = RequestMethod.POST)
    public @ResponseBody
    Map<String, Object> queryList(HttpServletRequest request) throws Exception {

        //首页ajax调用
        Map<String, Object> result = getParams(request);
        result.put("data", courseService.queryList(result));
        result.put("code", 0);
        result.put("success", true);
        return result;
    }

    @MethodInfo(name = "课程 - 查询列表")
    @RequestMapping(value = "/queryListrem.do", method = RequestMethod.POST)
    public @ResponseBody
    Map<String, Object> queryListrem(HttpServletRequest request,@ModelAttribute("user_id") String user_id) throws Exception {
        //首页ajax调用
        Map<String, Object> result = getParams(request);
//        result.put("data", courseService.queryList(result));
        result.put("data", RecommendTopic(Long.parseLong(user_id)));
        result.put("code", 0);
        result.put("success", true);
        return result;
    }

    public List<Map<String,Object>> RecommendTopic(Long uid){
        List<Long> userList;
        userList=courseService.getAllUserIDlist();
        Integer N=userList.size();
//        System.out.println("用户数量："+N);
        Long[][] sparseMatrix=new Long[N][N];//建立用户稀疏矩阵，用于用户相似度计算【相似度矩阵】
        for(int i=0;i<N;i++){
            for(int j=0;j<N;j++)
                sparseMatrix[i][j]=(long)0;
        }
        Map<Long, Integer> userItemLength = new HashMap<>();//存储每一个用户对应的不同物品总数  eg: A 3
        Map<Long, Set<Long>> itemUserCollection = new HashMap<>();//建立物品到用户的倒排表 eg: a A B
        Set<Long> items = new HashSet<>();//辅助存储物品集合
        Map<Long, Integer> userID = new HashMap<>();//辅助存储每一个用户的用户ID映射:user->id
        Map<Integer, Long> idUser = new HashMap<>();//辅助存储每一个ID对应的用户映射:id->user

        for(int i=0;i<N;i++){//依次处理N个用户
            Long user=userList.get((int)i);
            List<Long> itemlist=courseService.getTopicIDlistByUserID(user);
//            System.out.println("UserID:"+user+" 收藏："+itemlist);
            userItemLength.put(user,itemlist.size());
            //用户ID与稀疏矩阵建立对应关系
            userID.put(user,i);
            idUser.put(i,user);

            //建立物品--用户倒排表
            for(int j=0;j<itemlist.size();j++){
                Long topic=itemlist.get(j);
                if(items.contains(topic)){//如果已经包含对应的物品--用户映射，直接添加对应的用户
                    itemUserCollection.get(topic).add(user);
                }else{//否则创建对应物品--用户集合映射
                    items.add(topic);
                    //创建物品--用户倒排关系
                    itemUserCollection.put(topic,new HashSet<Long>());
                    itemUserCollection.get(topic).add(user);
                }
            }
        }
        //输出倒排关系表
//        System.out.println("输出倒排关系表：\n"+itemUserCollection.toString());
        //计算相似度矩阵【稀疏】
        Set<Map.Entry<Long, Set<Long>>> entrySet = itemUserCollection.entrySet();
        Iterator<Map.Entry<Long, Set<Long>>> iterator = entrySet.iterator();
        while (iterator.hasNext()){
            Set<Long> commonUsers=iterator.next().getValue();
            for(Long user_u:commonUsers){
                for(Long user_v:commonUsers){
                    if(user_u==user_v){
                        continue;
                    }
                    //计算用户u与用户v都有正反馈的物品总数
                    sparseMatrix[userID.get(user_u)][userID.get(user_v)]+=1;
                }
            }
        }
        //计算用户之间的相似度【余弦相似性】
        Integer recommendUserId = userID.get(uid);
        for(int j=0;j<sparseMatrix.length;j++){
            if(j!=recommendUserId){
                System.out.println(idUser.get(recommendUserId)+"--"+idUser.get(j)+"相似度:"
                        +sparseMatrix[recommendUserId][j]/Math.sqrt(userItemLength.get(idUser.get(recommendUserId))*userItemLength.get(idUser.get(j))));
            }
        }

        //计算指定用户recommendUser的物品推荐度
        Map<Long,Double> itemRecommendDegree=new HashMap<>();//topic->推荐度
        for(Long item:items){//遍历每一件物品
            //得到购买当前物品的所有用户集合
            Set<Long> users=itemUserCollection.get(item);
            //如果被推荐用户没有购买当前物品，则进行推荐度计算
            if(!users.contains(uid)){
                double RecommendDegree = 0.0;
                for(Long user:users){
                    //推荐度计算
                    RecommendDegree+=sparseMatrix[userID.get(uid)][userID.get(user)]/Math.sqrt(userItemLength.get(uid)*userItemLength.get(user));
                }
                itemRecommendDegree.put(item,RecommendDegree);
            }
        }
        System.out.println("TopicID,推荐度\n"+itemRecommendDegree);
        //取最大的5个
        if(itemRecommendDegree.size()<5){
            List<Long> list = itemRecommendDegree.entrySet().stream()
                    .sorted((entry1, entry2) -> entry2.getValue().compareTo(entry1.getValue()))
                    .map(entry -> entry.getKey()).collect(Collectors.toList())
                    .subList(0, itemRecommendDegree.size());
            List<Long> list1=courseService.findIDOrderByDate();
            for(int i=0;i<list1.size();i++){
                if(list.size()==5)
                    break;
                if(list.contains(list1.get(i)))
                    continue;
                list.add(list1.get(i));
            }
            System.out.println(list);
            return courseService.findByTopicidIn(list);
        }else {
            List<Long> list = itemRecommendDegree.entrySet().stream()
                    .sorted((entry1, entry2) -> entry2.getValue().compareTo(entry1.getValue()))
                    .map(entry -> entry.getKey()).collect(Collectors.toList())
                    .subList(0, 5);
            System.out.println(list);
            return courseService.findByTopicidIn(list);
        }

    }


    @MethodInfo(name = "课程 - 前台表单查询列表")
    @RequestMapping(value = "/queryWebList.do")
    public String queryWebList(HttpServletRequest request, ModelMap params) throws Exception {

        Map<String, Object> result = getParams(request);


        String aaaa=result.get("course_name_like").toString();
        //aaaa = new String(aaaa.getBytes("iso-8859-1"),"utf-8");//乱码转换
        result.remove("course_name_like");//移除原始值
        result.put("course_name_like",aaaa);//将乱码处理后的值,写入参数

        List<Map<String, Object>> datalist = courseService.queryList(result);
        params.put("data", datalist);
        params.put("aaaa", aaaa);//搜索的关键字

        return "course_search";


    }

    @MethodInfo(name = "课程 - 查询分页列表")
    @RequestMapping(value = "/queryPageList.do", method = RequestMethod.POST)
    public @ResponseBody
    Map<String, Object> queryPageList(HttpServletRequest request) throws Exception {
        Map<String, Object> result = getParams(request);
        result.put("start", Integer.valueOf(String.valueOf(result.get("start"))) - 1);
        Integer limit = Integer.valueOf(String.valueOf(result.get("limit")));
        result.put("start", Integer.valueOf(String.valueOf(result.get("start"))) * limit);
        result.put("data", courseService.queryPageList(result));
        result.put("code", 0);
        result.put("count", courseService.count(result));
        result.put("success", true);
        return result;
    }

}