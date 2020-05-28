import React, {FC, useEffect, useState} from 'react';
import "./Paths.css";
import {feedbackToProps, StateProps, stateToProps} from "../../../src/store/appStore";
import {connect} from "react-redux";
import {RouteComponentProps} from "react-router";
import {Path} from "../../http/httpTypes";
import {delPath, getPaths} from "../../http/http";
import Logotipo from "../../assets/Logotipo.svg"
import {
    Avatar,
    Button,
    Card,
    CardActions,
    CardContent,
    CardHeader,
    CardMedia,
    Collapse,
    IconButton,
    TextField,
    Typography
} from "@material-ui/core";
import GeneralServices from './../../services/GeneralServices.json'
import {MdDelete, MdExpandLess, MdExpandMore, MdExplore, MdFavorite} from "react-icons/md";

interface IProps extends RouteComponentProps<any>, StateProps {
}

export interface ICard {
    expand: boolean
    title: string
}

export interface IDiff {
    dif: string
    title: string
}

const Paths: FC<IProps> = (props) => {

    const [paths, setPaths] = useState<Path[]>([])
    const [search, setSearch] = useState<string>('')
    const [deleted, setDeleted] = useState<number>(-1)
    const [expanded, setExpanded] = useState<ICard>({expand: false, title: ''});


    useEffect(() => {
        if (props.token !== '')
            getPaths(props.token, 'owner', props.user, 'title', props.idiom.idiom).then(
                response => {
                    setPaths(response.data.content)

                }
            )
    }, [props.token])


    const handleTextfield = (event: any) => {
        setSearch(event.target.value)
    }

    const handleSearch = () => {
        if(search !== '' && search !== undefined)
        getPaths(props.token, 'title', search, 'owner', props.idiom.idiom).then(
            response => {
                setPaths(response.data.content)
            }
        )
        else seeAll()
    }
    const handleButton = (id: number) => {
        props.history.push(GeneralServices.paths.map + "/" + id)
    }

    const createNew = () => {
        props.history.push(GeneralServices.paths.map)
    }


    const deletePath = (id: number, index: number) => {
        if (props.token !== '')
            delPath(props.token, id, props.idiom.idiom).then(
                response => {
                    setDeleted(index)
                    props.setFeedback({type: "success", isOpen: true, message: props.idiom.paths.deleted})
                },
                err => {
                }
            )
    }

    useEffect(() => {
        paths.splice(deleted, 1)
        setDeleted(-1)
    }, [deleted])

    const seeAll = () => {
        getPaths(props.token, null, '', 'owner', props.idiom.idiom).then(
            response => {
                setPaths(response.data.content)
            }
        )
    }

    const handleExpandClick = (t: string) => {
        setExpanded({expand: !expanded.expand, title: t});
    };

    const getDiff = (diff: number) => {
        switch (diff) {
            case 1:
                return props.idiom.path.diffEasy
            case 2:
                return props.idiom.path.diffMedium
            case 3:
                return props.idiom.path.diffHard

        }
    }


    return (
        <div className="paths-wrapper">
            <p className='welcome-wrapper'>{props.idiom.paths.welcome}</p>
            <div className='paths-input-wrapper'>
                <TextField onChange={handleTextfield} className='textfield-input-wrapper'
                           label={props.idiom.paths.search}/>
                <Button onClick={handleSearch} className='button-input-wrapper'>{props.idiom.paths.doSearch}</Button>
                <Button onClick={seeAll} className='button-input-wrapper'>{props.idiom.paths.seeAll}</Button>
                <Button onClick={createNew} className='button-input-wrapper'>{props.idiom.paths.create}</Button>
            </div>

            {paths.map((p: Path, index: number) => (
                <div className='card-wrapper'>
                <Card className='root' >
                <CardHeader

                      avatar={
                             <Avatar aria-label="recipe" className='avatar' style={{'backgroundColor':"#3e8e41"}}>
                                 {p.owner.charAt(0)}
                             </Avatar>
                      }
                      title= {
                              <Typography gutterBottom variant="h6" style={{'fontWeight':"bold"}}>
                                 {p.title}
                              </Typography>
                      }
                      subheader={p.owner}
                >
                    </CardHeader>
                       {p.photos !== undefined ?
                         <CardMedia
                             className='media'
                             image={p.photos[0]}
                             title={p.title}
                         />
                      :
                          <CardMedia
                            className='media'
                             image={Logotipo}
                             title={p.title}
                          />
                    }
                <CardContent className='content-wrapper'>
                <Typography variant="body2" color="textPrimary" component="p">
                    <b>{props.idiom.path.distance}: </b> ?<p></p>
                    <b>{props.idiom.path.difficulty}: </b> {getDiff(p.diff)}<p></p>
                    <b>{props.idiom.path.topics}: </b>
                    {p.topics.map((t: string) => (
                    <span>{t}, </span>
                    ))}<p></p>

                    <Collapse   in={expanded.expand && expanded.title === p.title} timeout="auto" unmountOnExit>
                        <CardContent>
                            <Typography variant="body2" color="textSecondary" paragraph
                                        style={{"textAlign": "justify"}}>{p.description}</Typography>
                        </CardContent>
                    </Collapse>

                    <IconButton style={{"marginTop":"-20px"}}
                        onClick={() => handleExpandClick(p.title)}
                        aria-expanded={expanded.expand}
                        aria-label="show more">
                        {expanded.expand && expanded.title === p.title ?
                            <MdExpandLess />
                            :
                            <CardMedia
                                className='media'
                                image={Logotipo}
                                title={p.title}
                            />
                        }
                        <CardContent className='content-wrapper'>
                            <Typography variant="body2" color="textPrimary" component="p" style={{"width": "90%"}}>
                                <b>{props.idiom.path.distance}: </b> ?<p></p>
                                <b>{props.idiom.path.difficulty}: </b> {getDiff(p.diff)}<p></p>
                                <b>{props.idiom.path.topics}: </b>
                                {p.topics.map((t: string) => (
                                    <span>{t}, </span>
                                ))}<p></p>
                                <IconButton
                                    onClick={() => handleExpandClick(p.title)}
                                    aria-expanded={expanded.expand}
                                    aria-label="show more">
                                    {expanded.expand && expanded.title === p.title ?
                                        <MdExpandLess/>
                                        :
                                        <MdExpandMore/>
                                    }
                                </IconButton>
                            </Typography>

                </CardContent>


                <CardActions disableSpacing className='action-wrapper'>
                    <div className='paths-buttons-wrapper'>
                        <Button className='go-button-wrapper'
                                onClick={() => handleButton(p.id)}><MdExplore className='icon-button'/>
                                {props.idiom.path.open}</Button>
                        {props.user === p.owner ?
                        <Button className='go-button-wrapper'
                                onClick={() => deletePath(p.id, index)}><MdDelete className='icon-button'/>
                                {props.idiom.path.delete}</Button>
                            :
                        <Button><MdFavorite className='icon-button'/></Button>}
                    </div>
                </CardActions>

                </Card>
                </div>
            ))}

        </div>
    );
}

export default connect(stateToProps, feedbackToProps)(Paths)
